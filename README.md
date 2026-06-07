# MindForge AI 🧠✨

MindForge AI is an advanced, intelligent educational content engine for Android. It harnesses the power of the **DeepSeek API** to dynamically generate comprehensive, structured knowledge on *any* topic—ranging from programming and mathematics to history, medicine, and the arts. 

The application transforms complex topics into easily digestible formats, offering interactive visual mind maps, detailed explanations, code snippets, charts, and step-by-step mathematical breakdowns.

## 🚀 Features

*   **DeepSeek AI Integration**: Leverages the DeepSeek Chat completion API to intelligently break down user-provided topics into highly structured JSON formats, covering explanations, mind map data, code snippets, charts, and mathematical formulas.
*   **Dynamic Visualizations**: 
    *   **Mind Maps**: Interactive visual representation of topics using custom views (`TreeMindMapView`, `MindMapCanvasView`).
    *   **Charts**: Data visualizations generated on the fly using `MPAndroidChart` to explain data-driven concepts.
*   **Rich Content Formatting**:
    *   **Markdown Support**: Beautifully renders bolding, italics, lists, and general text formatting using a custom `MarkdownRenderer`.
    *   **LaTeX Math Rendering**: Formats complex mathematical formulas (e.g., $E = mc^2$, fractions, roots) correctly on screen using `LaTeXConverter`.
*   **Multi-Modal Learning Fragments**:
    *   `ExplanationFragment`: Textual overviews, key concepts, and real-world examples.
    *   `CodeFragment`: Syntax-highlighted programming examples relevant to the topic.
    *   `MathStepsFragment`: Logical, step-by-step breakdowns for procedural learning or mathematical proofs.
    *   `ChartFragment`: Renders Bar, Line, and Scatter charts based on AI-generated datasets.
*   **Interactive Chatbot**: Have a continuous, context-aware conversation about your educational topics with the integrated `ChatBotActivity`.
*   **User Management & Cloud**: 
    *   Firebase Authentication (Sign up / Log in).
    *   Firebase Cloud Firestore and Storage support.
*   **Local Storage**: Uses **Room Database** to securely save user history and personalized learning playlists locally on the device.

## 🛠️ Technology Stack

*   **Platform**: Android (Min SDK 25, Target SDK 36)
*   **Language**: Java / Android SDK
*   **Architecture & Libraries**:
    *   **OkHttp**: Robust networking to communicate with DeepSeek API.
    *   **Room Database**: Local persistence for history and playlists.
    *   **Firebase**: Authentication (Email/Password & Google Sign-In) and Firestore.
    *   **MPAndroidChart**: Powerful chart rendering.
    *   **Facebook Shimmer**: Smooth loading placeholders.

## 📦 Project Structure

*   `com.superior.mindforgeai`: Root package.
    *   `DeepSeekService.java`: Core networking class that builds complex system prompts and handles DeepSeek API requests.
    *   `MainActivity.java` / `ContentActivity.java`: Core navigation and content display logic.
    *   `MindMapCanvasView.java` / `TreeMindMapView.java`: Custom canvas drawing for mind map trees.
    *   `LaTeXConverter.java` / `MarkdownRenderer.java`: Parsing AI-generated text and LaTeX strings into displayable Android UI.
    *   `*Fragment.java`: UI components for different learning modalities (Code, Math, Explanations, Charts).
    *   `*Entity.java` / `*Dao.java` / `AppDatabase.java`: Room database components for History and Playlists.

## ⚙️ Setup and Installation

1.  **Clone the Repository**:
    ```bash
    git clone https://github.com/your-username/mindforge-ai.git
    ```
2.  **Open in Android Studio**: Open the `mindforge-ai` directory in Android Studio.
3.  **Firebase Configuration**: 
    *   Ensure `google-services.json` is properly placed in the `app/` directory.
    *   Configure Firebase Authentication in your Firebase console.
4.  **DeepSeek API Key**:
    *   The app uses `SharedPreferences` to store the API key. 
    *   By default, there is a fallback API key in `DeepSeekService.java`. For production, ensure users can input their own key, or securely manage the key on a backend server.
5.  **Build and Run**: Sync Gradle files and click the Run button to deploy to an emulator or physical device.

## 🎨 UI & Aesthetics

MindForge AI uses standard Material UI components enhanced by custom Canvas drawing algorithms for mind maps, and polished with Shimmer loading effects to create a seamless, futuristic learning experience.

## 🛡️ Permissions Required

*   `INTERNET`: To communicate with DeepSeek AI and Firebase.
*   `ACCESS_NETWORK_STATE`: To verify connectivity before making API calls.

## 🤝 Contributing

Contributions are welcome! Please open an issue or submit a Pull Request if you'd like to improve the app.

---
*Created with ❤️ by the MindForge AI Team.*
