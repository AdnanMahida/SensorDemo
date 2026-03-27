# SensorDemo

## Overview

This project is an **Sensor Demo** built using **Android Kotlin**.

---

## Apk Build

For Demo download [APK](release/build/SensorDemo_V1.0_27_03_2026-production-release-unsigned.apk)

## Screenshots

![](release/screenshot/img.png)

![](release/screenshot/img_1.png)

## Points of optimizing for low memory devices

* Used Kotlin Coroutines instead of Java Legacy Thread.
* Used RecyclerView with ListAdapter Diff-Util instead of ListView for efficient recycling.
* Removed/Reduced Recyclerview animations.
* Used ConstraintLayout instead of multiple nested LinearLayouts.

## Architecture

```sh
main
 └── 
     core/
       └── BaseActivity.kt

     data/
       └── api       
       └── mapper
       └── model

     di/
       └── AppModule.kt

     domain/
       └── dataprocessor
       └── repository
       └── usecase

     presentation/
       └── adapter
       └── main
       └── viewmodel

     utils/
       └── helper

test[unitTest]
  └── data/
  └── di
  └── domain

```

## Dependencies & Versions

Below are the key dependencies and their respective versions used in this project:

| Library        | Version |
|----------------|---------|
| agp            | 8.13.2  |
| kotlin         | 2.0.21  |
| material ui    | 1.13.0  |
| hilt           | 2.51.1  |
| retrofit       | 2.11.0  |
| coroutine      | 1.10.2  |
| coroutine-test | 1.8.1   |
| gson           | 2.11.0  |
| junit          | 4.13.2  |
| androidx junit | 1.3.0   |
| mockk          | 1.13.11 |

## Setup & Installation

1. **Clone the repository:**
   ```sh

   git clone https://github.com/AdnanMahida/SensorDemo.git 
   cd SensorDemo

   ```
2. **Open the project in Android Studio**
3. **Sync Gradle:** Click `Sync Now` when prompted.
4. **Run the app on an emulator or physical device.**
