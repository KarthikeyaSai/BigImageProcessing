package com.example;
import org.apache.spark.api.java.JavaPairRDD;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.input.PortableDataStream;
import org.apache.spark.sql.SparkSession;
import org.imgscalr.Scalr;
import org.apache.spark.broadcast.Broadcast;
import org.apache.hadoop.conf.Configuration;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import org.apache.commons.io.FileUtils;
import org.apache.hadoop.fs.FileSystem;
import org.apache.hadoop.fs.Path;

public class Main {
    public static void main(String[] args) throws IOException {
        SparkSession spark = SparkSession.builder()
                .appName("Spark Image ETL")
                .master("local[*]")
                .getOrCreate();

        JavaSparkContext jsc = new JavaSparkContext(spark.sparkContext());

        String hdfsUri = "hdfs://localhost:9000";
        String inputPath = hdfsUri + "/input_images/val/NORMAL";
        String outputPath = hdfsUri + "/processed_images";

        // Note: You should ensure the output directory is clean before running the job.
        // FileSystem fs = FileSystem.get(spark.sparkContext().hadoopConfiguration());
        // fs.delete(new Path(outputPath), true); // Deletes the output directory if it exists

        Broadcast<SerializableConfiguration> confBroadcast = jsc.broadcast(new SerializableConfiguration(jsc.hadoopConfiguration()));

        JavaPairRDD<String, PortableDataStream> imagesRdd = jsc.binaryFiles(inputPath, 1);

        imagesRdd.foreach(tuple -> {
            String filename = new Path(tuple._1()).getName();
            PortableDataStream pds = tuple._2();
            byte[] imageBytes = pds.toArray();

            try (ByteArrayInputStream bis = new ByteArrayInputStream(imageBytes)) {
                BufferedImage image = ImageIO.read(bis);

                // Grayscale
                BufferedImage grayImage = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_BYTE_GRAY);
                grayImage.getGraphics().drawImage(image, 0, 0, null);

                // Resize
                BufferedImage resizedImage = Scalr.resize(grayImage, 256);

                // Save to HDFS
                Path outputFilePath = new Path(outputPath, filename);
                FileSystem fs = FileSystem.get(confBroadcast.value().get());
                try (ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
                    ImageIO.write(resizedImage, "jpeg", bos);
                    try (org.apache.hadoop.fs.FSDataOutputStream out = fs.create(outputFilePath, true)) {
                        out.write(bos.toByteArray());
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        });

        System.out.println("Image processing complete. Check the " + outputPath + " directory in HDFS.");

        spark.stop();
    }
}