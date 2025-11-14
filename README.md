# Big Image Processing with Apache Spark

This project demonstrates how to use Apache Spark to perform a simple ETL (Extract, Transform, Load) process on a large number of images. The process involves reading images from HDFS, converting them to grayscale, resizing them, and writing them back to HDFS.

## Prerequisites

Before you begin, ensure you have the following installed:

*   Java 17 or later
*   Apache Maven
*   Apache Spark
*   Hadoop (with HDFS)

## Setup

1.  **Clone the repository:**

    ```bash
    git clone <repository-url>
    cd <repository-name>
    ```

2.  **Create HDFS directories:**

    Create the necessary directories in HDFS for input and output images:

    ```bash
    hdfs dfs -mkdir -p /input_images/val/NORMAL
    ```

3.  **Upload images to HDFS:**

    Upload your images to the HDFS directory you just created. For example, to upload images from the `chest_xray/val/NORMAL` directory:

    ```bash
    hdfs dfs -put chest_xray/val/NORMAL/* /input_images/val/NORMAL/
    ```

## Running the project

1.  **Compile the project:**

    Navigate to the `backend` directory and use Maven to compile the project and create a fat jar that includes all dependencies:

    ```bash
    cd backend
    mvn clean install
    ```

2.  **Run the Spark job:**

    Use `spark-submit` to run the image processing job. Make sure to use the `jar-with-dependencies` file.

    ```bash
    spark-submit --class com.example.Main ./target/spark-image-etl-1.0-SNAPSHOT-jar-with-dependencies.jar
    ```

## Output

After the Spark job completes, the processed images will be available in the `/processed_images` directory in HDFS.

You can list the processed images using the following command:

```bash
hdfs dfs -ls /processed_images
```

To copy a processed image from HDFS to your local file system, use the `hdfs dfs -get` command:

```bash
hdfs dfs -get /processed_images/<image-name> <local-destination-path>
```
