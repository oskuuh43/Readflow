# Readflow

Readflow is an Android ebook reader built with Kotlin and Jetpack Compose. It is designed around a simple idea: reading should be comfortable and flexible.

Instead of traditional page-based navigation, Readflow focuses on continuous scrolling, allowing readers to read ebooks in a format that feels more natural and uninterrupted.

The idea for the application came from my own frustration with reading ebooks using traditional page-based navigation format. This app aims to solve this frustration, creating a simple ebook reader UI focused on dividing books into scrollable chapters instead of the traditional way of structuring books by pages.

## Features

- **EPUB support** – Import and read EPUB files. 
- **Continuous scrolling** – Read books by scrolling through the content instead of turning pages.
- **Table of contents** – Browse the book's chapters and navigate between them.
- **Customizable reading experience**
    - Adjustable font size
    - Multiple font families
    - Adjustable line height
    - Light, dark, sepia, and system themes
- **Reading progress** – Save and restore your reading position for each book.
- **Book library** – Import and manage multiple EPUB files.
- **Cover images** – Display book covers in the library when available.
- **Local storage** – Imported books are copied to the app's private storage.

## Screenshots

*Screenshots will be added here once the application is ready for its first release.*


## Technologies

Readflow is built using the following technologies and libraries:

- **Kotlin** – Main programming language.
- **Jetpack Compose** – Modern Android UI toolkit.
- **Material 3** – UI components and theming.
- **Readium Kotlin Toolkit** – EPUB parsing and reading functionality.
- **DataStore** – Persistent storage for reading preferences.
- **AndroidX Fragment** – Hosting the Readium EPUB navigator.

## Project structure

The project follows a simple separation between data handling, domain models, and UI components.

```text
com.oskuuh43.readflow
│
├── MainActivity.kt                          - Main Android activity and application entry point.
├── ReadflowApp.kt                           - Controls the main app flow and navigation between the library and reader.
│
├── data
│   ├── preferences
│   │   └── ReadingPreferencesRepository.kt  - Stores and retrieves reading preferences using DataStore.
│   ├── reader
│   │   └── ReadiumPublicationOpener.kt      - Opens EPUB publications and extracts their cover images using Readium.
│   ├── repository
│   │   └── BookRepository.kt                - Manages library information, including book details and reading progress.
│   └── storage
│       └── BookStorage.kt                   - Handles importing, storing, and deleting EPUB files and cover images.
│
├── domain
│   └── Book.kt                              - Data model representing a book in the library.
│
└── ui
    ├── library
    │   └── LibraryScreen.kt                 - Displays the book library and handles importing and removing books.
    ├── reader
    │   ├── EpubReaderFragment.kt            - Hosts the Readium EPUB reader and handles reading preferences and progress.
    │   ├── ReaderScreen.kt                  - Provides the reader interface, including the toolbar, table of contents, and settings.
    │   └── ReaderSessionViewModel.kt        - Shares reading state and communication between the reader interface and EPUB reader.
    └── theme
        ├── Color.kt                         - Defines the application's color values.
        ├── Theme.kt                         - Defines the application's light, dark, and sepia themes.
        └── Type.kt                          - Defines the application's typography.
```

## Installing the APK

*Instructions for downloading and installing the release APK will be added here once the first release is available.*

## Running on a physical Android device

*Instructions for running Readflow on a physical Android device will be added here after device testing has been completed.*

## Development status

Readflow is currently under development, with EPUB reading as its primary focus. PDF and TXT support wll be added in future versions of the app