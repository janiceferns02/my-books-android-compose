📚 My Books — Android App

A modern Android application to manage your personal book collection, built using Jetpack Compose and following clean architecture principles.

✨ Features  
📖 Add books with title, author, description, and cover image  
📸 Select book cover via Camera or Gallery  
✅ Mark books as Read / Unread with confirmation dialog  
🗑️ Delete books with smooth UX and confirmation  
🎯 Search books with debounce
🎨 Smooth animations for better user experience  

📱 Screens

🛠 Tech Stack  
* Kotlin  
* Jetpack Compose  
* MVVM Architecture  
* Navigation Component
* Room Database
* Coroutines & Flow
* Coil for image loading
* Activity Result APIs (Camera & Gallery)

🧠 Architecture  

This project follows a clean MVVM architecture with unidirectional data flow:

* UI (Compose) → Displays state & sends user actions
* ViewModel → Handles business logic & state
* Repository → Abstracts data layer
* Room DB → Local persistence

🔄 State Handling  
* StateFlow → UI state (book list, book details)
* SharedFlow → One-time events (navigation, toasts)
 
📸 Image Handling  
* Camera integration using ActivityResultContracts.TakePicture()
* Gallery selection using ActivityResultContracts.GetContent()
* Image URI stored in Room database as a string
* Displayed using Coil (AsyncImage)

🎯 UX & Design Highlights  
* Bottom sheet for adding books (clean and modern UX)  
* Confirmation dialogs for critical actions (delete, status change)
* Navigation transitions for smooth screen flow

🚀 What I Focused On  
* Clean and scalable architecture
* Proper state management with Flow
* Separation of concerns (UI vs business logic)
* Real-world UX patterns (dialogs, animations, feedback)

⭐ If you like this project

Give it a ⭐ on GitHub — it helps a lot!

