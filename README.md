# ASCII Art Image Converter (OOP Ex3)

**Course:** Object-Oriented Programming — Exercise 3
**Repository:** [https://github.com/shirelmimoun1-arch/oop-ex3](https://github.com/shirelmimoun1-arch/oop-ex3)
**Authors:** Shirel Mimoun and Talia Cohen

---

## 🎨 Project Overview

This project is an implementation of an **ASCII Art Generator**, developed as part of Exercise 3 in the Object-Oriented Programming course. The program takes a regular image as input and converts it into its **ASCII art equivalent** by analyzing pixel intensity and mapping brightness values to characters.

The goal of this exercise is to strengthen object-oriented design skills by building a modular image-processing pipeline that performs image analysis, transformation, and rendering using clean and extensible Java code. The project demonstrates how visual data can be transformed into a textual representation while maintaining structural resemblance to the original image.

This assignment focuses on algorithmic thinking, abstraction, and separation of responsibilities between image loading, processing logic, ASCII mapping, and output generation.

---

## 🧱 Project Features

* Load an image from file
* Analyze pixel brightness and intensity
* Convert pixel data into ASCII characters based on light-to-dark mapping
* Adjustable resolution / scaling for ASCII output
* Output displayed as text (console or file)
* Modular pipeline for easy extension and customization
* Clean object-oriented separation between components

---

## 🖥️ Technologies & Architecture

* **Language:** Java
* **IDE:** IntelliJ IDEA
* **Build system:** Plain Java project, built and run directly via IntelliJ IDEA (no Maven/Gradle)

### Object-Oriented Design

The project emphasizes:

* **Encapsulation:** Each component manages its own internal data and logic.
* **Inheritance & Abstraction:** Shared interfaces or abstract classes define common behaviors.
* **Polymorphism:** Different image processors or output strategies can be swapped without changing the core logic.
* **Separation of concerns:** Distinct classes for image handling, ASCII conversion, and output rendering.

Typical components include:

* `ImageLoader` – reads and parses image files
* `AsciiConverter` – maps pixel brightness to ASCII characters
* `BrightnessCalculator` – computes luminance values
* `AsciiRenderer` – prints or saves the ASCII result
* `Main` – entry point of the application

---

## 🎯 Project Objective

The main objective is to:

1. Accept an input image
2. Convert it to grayscale or brightness values
3. Map each pixel to a corresponding ASCII character
4. Display a text-based representation of the image

The output visually resembles the original image but is created entirely using characters such as `@`, `#`, `*`, `.` and more.

---

## 🚀 How to Run

1. Clone the repository:

```bash
git clone https://github.com/shirelmimoun1-arch/oop-ex3.git
```

2. Open the project in IntelliJ IDEA.
3. Ensure the Project SDK is properly set (JDK 11 or higher recommended).
4. Locate the class containing `public static void main(String[] args)`.
5. Run the program.
6. Provide the path to an image file when prompted (or configure it in the code).
7. View the generated ASCII art in the output.

---

## 📂 Project Structure (Typical)

```
/oop-ex3
├── src/
│   ├── image/
│   │   ├── ImageLoader.java
│   │   └── BrightnessCalculator.java
│   ├── ascii/
│   │   ├── AsciiConverter.java
│   │   └── AsciiRenderer.java
│   └── Main.java
```

*(Adjust paths to exact package structure if needed)*

---


## ✅ Acknowledgements

This project was developed as part of the Object-Oriented Programming course at the Hebrew University of Jerusalem (HUJI).

---

## 📎 License

For educational use only.
