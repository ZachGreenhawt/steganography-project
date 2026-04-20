# Steganography Project

This project was developed for my AP Computer Science A class. It is a Java-based steganography application that hides and reveals images and text within other images by modifying the low-order bits of pixel color values. The project also includes tools to help detect whether an image may contain hidden data.

## Overview

Steganography is the practice of concealing information inside another file or medium so that the hidden content is not obvious. In this project, images and text are encoded into the least significant bits of RGB pixel values, then later revealed or analyzed.

## Features

- Hide one image inside another image
- Reveal a hidden image from an encoded image
- Hide text inside an image
- Reveal hidden text from an image
- Compare two images for differences
- Highlight the area where two images differ
- Analyze images for possible hidden content

## My Contribution

For this AP CSA project, I specifically implemented the core logic in the following files:

- `Main.java`  
  - Organized the overall program flow
  - Set up execution and testing of the project features

- `DetectSteganography.java`  
  - Built the detection-related functionality
  - Worked on analyzing hidden-image patterns and testing encoded images

- `Steganography.java`  
  - Implemented the main encoding and decoding algorithms
  - Added methods for:
    - clearing the low bits of a pixel
    - setting low bits based on another color
    - hiding one image inside another
    - revealing a hidden image
    - checking whether one image can be hidden in another
    - comparing images
    - finding differences between images
    - highlighting the area of difference
    - encoding text into integer values
    - decoding integer values back into text
    - hiding text in an image
    - revealing text from an image

The remaining classes were part of the provided project framework and were used to support the image-processing system.

## How It Works

This project uses least significant bit (LSB) encoding:

- The lowest 2 bits of each RGB color value are used to store hidden data
- Because only the lowest bits are changed, the image usually looks almost the same to the human eye
- The hidden content can later be reconstructed by extracting those bits

## Project Structure

```text
steganography-project/
├── src/
│   ├── Main.java
│   ├── DetectSteganography.java
│   ├── Steganography.java
│   └── supporting framework classes
├── resources/
│   └── test images
├── README.md
└── .gitignore