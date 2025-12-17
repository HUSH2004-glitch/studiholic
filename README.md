# Studiholic - Simplify. Summarize. Succeed.

Welcome to the **Studiholic Kotlin App**! This project demonstrates a powerful yet simple "AI" summarizer that runs locally providing privacy and speed without needing flashy external APIs.

## Project Structure

This project is divided into two main parts:

1.  **Backend (Python)**: The brain. It processes text and PDFs to generate summaries.
2.  **Frontend (Android/Kotlin)**: The face. It provides a clean interface for you to interact with.

```
StudiholicKotlin/
├── backend/            # Python Server
│   ├── server.py       # Main Logic (Flask App)
│   └── requirements.txt
└── android/            # Android App
    ├── app/src/main/java/com/studiholic/   # Kotlin Code
    └── ...
```

## How It Works ( The Flow )

1.  **User Input**: You type text or upload a file in the Android App (MainActivity).
2.  **Network Request**: When you click "Summarize" or "Explain", the Android app uses a library called **Retrofit**.
    *   It sends a HTTP POST request to `http://10.0.2.2:5000/summarize` (or `/explain`).
    *   `10.0.2.2` is a special address that lets the Android Emulator talk to your PC's localhost.
3.  **Backend Processing**:
    *   The **Flask** server receives the text.
    *   It uses **Sumy** (a text summarization library) to analyze the text.
    *   **LSA (Latent Semantic Analysis)** is used for summaries (finding the "gist").
    *   **LexRank** is used for explanations (finding key pivotal sentences).
4.  **Response**: The server sends back a JSON response: `{"result": "Your summary here..."}`.
5.  **Display**: The Android app receives this JSON, parses it, and displays it in the ScrollView.

## How to Run

### 1. Start the Backend
Open your terminal (Command Prompt or PowerShell) and run:

```bash
cd backend
pip install -r requirements.txt
python server.py
```
*Wait until you see "Running on http://0.0.0.0:5000".*

### 2. Run the Android App
*   Open **Android Studio**.
*   Select "Open" and choose the `StudiholicKotlin/android` folder.
*   Wait for Gradle to sync (download dependencies).
*   Press the **Run** (Play) button to launch the app on an Emulator.
*   *Note: Ensure your Emulator has internet access enabled to reach the localhost.*

## Key Features

*   **Summarization**: Quickly condensed text.
*   **Explanation**: A list of key points for a deeper understanding.
*   **Clean UI**: Dark mode aesthetic with Glassmorphism hints.
*   **About Page**: Animated logo using native Android animations.

## Troubleshooting

*   **"Connection Error"**: Make sure the Python server is running!
*   **"Cleartext Traffic"**: If you see this error (should be fixed in Manifest), it means Android blocked non-HTTPS traffic. We enabled `usesCleartextTraffic="true"` to allow local connection.

---
**Studiholic** - Learn Smarter, Not Harder.
