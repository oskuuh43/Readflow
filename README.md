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
    - Adjustable paragraph spacing
    - Light, dark, sepia, and system themes
- **Reading progress** – Save and restore your reading position for each book.
- **Book library** – Import and manage multiple EPUB files.
- **Cover images** – Display book covers in the library when available.
- **Local storage** – Imported books are copied to the app's private storage.

## Screenshots

### Library
<img width="393" height="879" alt="Library Sepiamode" src="https://github.com/user-attachments/assets/60d68de4-159f-44c7-99c0-957d0ce1ea0b" />




### Reader

The reader supports a clean reading view with hidden controls, as well as an interface with navigation and reading options.

| Controls hidden | Controls visible |
|:--:|:--:|
| <img width="380" alt="Reader controls hidden sepia" src="https://github.com/user-attachments/assets/67a765b2-319f-4acc-bd5c-2efdeb19b50e" /> | <img width="380" alt="Reader controls visible sepia" src="https://github.com/user-attachments/assets/1b65dfd4-1a77-4867-ad39-9b43f10b73f2" /> |




### Reading Settings
<img width="393" height="880" alt="Reading Settings Sepia" src="https://github.com/user-attachments/assets/7018c685-ded6-4298-b71d-cbb0147f1777" />




### Themes
| Light | Dark | Sepia |
|:--:|:--:|:--:|
| <img width="250" alt="Reader lightmode" src="https://github.com/user-attachments/assets/ad448c30-08a5-43d0-a77a-742b427429bd" /> | <img width="250" alt="Reader darkmode" src="https://github.com/user-attachments/assets/7a990023-9c76-4b8f-8af0-5c6f8b02cdcc" /> | <img width="250" alt="Reader sepiamode" src="https://github.com/user-attachments/assets/2c86c61d-9f57-40f7-8ea0-f83898cc3ae2" />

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

## Downloading and Installing the APK

1. Open the [latest release](https://github.com/oskuuh43/Readflow/releases/latest).
2. Download `app-release.apk` to your Android device.
3. Open the downloaded APK from your Downloads folder.
4. If prompted, allow your file manager to install apps from this source.
5. Return to the installer and tap **Install**.
6. Once installation is complete, open Readflow.


## Development status

Readflow is currently under development, with EPUB reading as its primary focus. PDF and TXT support wll be added in future versions of the app
