# How to Run Studiholic (Detailed Guide)

## Part 1: Running the Backend (The Brain)
The backend must be running first. It's the server that processes your requests.

1.  **Open a Terminal**:
    *   Press `Windows Key` + `R`, type `cmd`, and hit Enter.
    *   OR search for "Command Prompt" or "PowerShell".
2.  **Navigate to the Backend Folder**:
    Type the following commands (press Enter after each):
    ```bash
    cd "C:\Users\Hush\OneDrive\Desktop\studiholic\StudiholicKotlin\backend"
    ```
3.  **Install Requirements** (One time setup):
    ```bash
    pip install -r requirements.txt
    ```
4.  **Start the Server**:
    ```bash
    python server.py
    ```
    *You should see a message saying `Running on http://0.0.0.0:5000`.*
    **Keep this window open!** If you close it, the app stops working.

---

## Part 2: Running the Frontend (The App)
We generally run the app on an **Emulator** first because it's easier to connect to the backend.

1.  Open **Android Studio**.
2.  Click **File > Open** and select the folder:
    `C:\Users\Hush\OneDrive\Desktop\studiholic\StudiholicKotlin\android`
3.  Wait for the project to load (Gradle Sync).
4.  In the top toolbar, look for the **Play (Run)** button (Green triangle).
5.  Select a device (e.g., "Pixel 4 API 33") and click Run.
    *   *If you don't have a device, go to Device Manager and create one.*

---

## Part 3: Running on a Physical Phone?
**Can you transfer the code to your phone?**
No, you transfer the **Compiled App (APK)**, but there is a catch.

Since the backend is running on your **PC**, your phone needs to know how to reach your PC.

### Steps to Run on Real Phone:
1.  **Same Wi-Fi**: Connect your Phone and PC to the exact same Wi-Fi network.
2.  **Find PC IP Address**:
    *   Open Command Prompt on PC.
    *   Type `ipconfig` and find the "IPv4 Address" (e.g., `192.168.1.5`).
3.  **Update Code**:
    *   In Android Studio, open `MainActivity.kt`.
    *   Change `BASE_URL`:
        ```kotlin
        // private const val BASE_URL = "http://10.0.2.2:5000/"  <-- Delete this
        private const val BASE_URL = "http://192.168.1.5:5000/" // <-- Use your PC IP
        ```
4.  **Run on Device**:
    *   Connect your phone via USB (Enable USB Debugging).
    *   In Android Studio, select your phone in the device dropdown and click Run.

**Why is this hard?**
Because the "Brain" (Python) is on your Laptop, and the "Body" (App) is on your Phone. They need to talk over the network.
