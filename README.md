# YMKL - Satellite Tracker

This is an Android application that tracks the position of a satellite in real-time on a map.

## Features

*   Displays the current position of the satellite (CSS) on a Yandex Map.
*   Shows the future trajectory of the satellite.
*   Option to toggle between short and long track predictions.

## Setup

To build and run this project, you need to provide your own Yandex MapKit API key.

1.  Obtain an API key from the [Yandex MapKit Developer Dashboard](https://developer.tech.yandex.ru/services/).
2.  Create a file named `local.properties` in the root directory of the project.
3.  Add the following line to `local.properties`, replacing `YOUR_API_KEY` with the key you obtained:

    ```
    MAPKIT_API_KEY=YOUR_API_KEY
    ```

4.  Build and run the application.

## How it works

The application fetches Two-Line Element (TLE) data for the satellite from Celestrak. This data is then used to calculate the satellite's orbit and predict its future positions using the `predict4java` library. The track and current position are then displayed on a Yandex Map using the MapKit SDK.
