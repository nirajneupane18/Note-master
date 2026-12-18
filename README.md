# Note Master — AI Student Notes & Personal Study Assistant

**Made by Niraj Neupane • Dang, Nepal**

Note Master is an offline-first Android study studio built with **Kotlin, Jetpack Compose, Material 3, Room SQLite, DataStore, and on-device ML Kit OCR (Latin + Devanagari)**.

## Key Features
- **Marvel-Style Dynamic Cinematic Intro**: Cosmic particle warp, kinetic flash panels, AI-generated Note Master emblem, metallic title slam, and animated VFX reveal for **Made by Niraj Neupane • Dang, Nepal** with the **Nepali National Flag**.
- **Personal AI Companion (Myra / Sarina / Maria)**:
  - Remembers your name once (`bossName`) and greets you proactively with affectionate study encouragement (`Babe`, `Baby`, `Honey`).
  - Animated blinking AI eyes that track touch/drag + real-time voice waveform visualizer.
  - Speaks in **English (`en`)**, **Hindi (`hi`)**, and **Nepali (`ne`)** with per-persona pitch & rate.
  - Optional online Gemini API key plug-in in Settings (100% offline by default).
- **Batch OCR & Document Scanner (1–100+ Files)**:
  - Parallel worker pool scanning 1–100+ images (`JPG`, `PNG`, `WEBP`), multi-page `PDF`s (via `PdfRenderer` + ML Kit), `DOCX`, `TXT`, and `MD`.
  - Live progress bar, Pause/Resume, Retry Failed, and automatic OCR noise cleanup.
- **White Computer-Print & Ruled Lined Paper Viewer + Auto-Highlighter**:
  - Automatically color-codes **Definitions**, **Formulas/Equations**, **Laws & Key Facts**, and **Dates & Names**.
- **Batch Summarizer (1–50 Notes Simultaneously)**:
  - TextRank + TF-IDF extractive summarizer producing both individual summaries and a combined **Master Study Sheet** (Short / Medium / Detailed).
- **4-Option MCQ Quiz & 3D Flip Flashcards**:
  - Generates A/B/C/D quizzes with streaks, points, optional 25s timer, source explanations, confetti celebration, and score history.
  - 3D flip flashcards with Leitner spaced repetition (`Again / Hard / Good / Easy`).
- **Full Offline Export**:
  - Export single notes or all notes merged as one book in **PDF**, **PNG**, **TXT**, **Markdown (`.md`)**, and **HTML**.

## GitHub Upload & Automated APK Build
Every file in this repository is strictly under **25 MB**, so you can upload the entire folder directly via GitHub web drag-and-drop or `git push`.

1. Push or upload this repository to GitHub (`main` branch).
2. Open the **Actions** tab in your GitHub repository.
3. Click **Build Note Master Android APK** (runs automatically on push to `main`, or trigger manually via **Run workflow**).
4. Once complete, download **NoteMaster-Debug-APK** from the workflow run's **Artifacts** section and install `app-debug.apk` on any Android device!
