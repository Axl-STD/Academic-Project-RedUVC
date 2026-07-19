# Project Plan

Red social para estudiantes de la universidad UVG para publicar y visualizar proyectos estudiantiles. La app usa PHP para el backend, XML con ConstraintLayout y ViewBinding. Incluye Splash Screen, Login, Menu Principal (estilo Instagram), Proyectos Destacados, Búsqueda con filtros y Perfil de Usuario. Roles: Estudiante, Docente, Director y Administrador. Funcionalidades de likes (sin duplicados) y comentarios (máximo 3, con moderación de palabras inapropiadas en español). Estética minimalista, animaciones fluidas, bordes redondeados y colores específicos: #20b315, #343434, #e3e3e3, #0e0e0e. Full Edge-to-Edge y Material Design 3.

## Project Brief

# Project Brief: RedUVG

### Features
* **Role-Based Authentication**: Secure access system supporting Student, Teacher, Director, and Administrator roles, including personalized user profiles.
* **Project Discovery Feed**: A minimalist, Instagram-style feed for browsing student projects, featuring "Featured Projects" and an immersive edge-to-edge layout.
* **Advanced Search & Filtering**: Efficient project discovery using specialized filters (year, career, semester) to navigate university content.
* **Moderated Social Interaction**: Engagement features including unique "likes" and a commenting system limited to 3 entries per project with automated Spanish profanity filtering.

### High-Level Technical Stack
* **Kotlin**: Core language.
* **XML with ConstraintLayout & ViewBinding**: As requested by the user for performance and specific project requirements.
* **PHP Backend**: To connect to the database.
* **Retrofit & Moshi**: For networking.
* **Material Design 3**: For UI components and styling.
* **Glide/Coil**: For image loading (needed for project thumbnails and profile pics).

## Implementation Steps
**Total Duration:** 4h 28m 26s

### Task_1_SetupThemeAuth: Initialize the project with Material 3 theme using the specified color palette (#20b315, #343434, #e3e3e3, #0e0e0e). Enable ViewBinding and implement the Splash Screen and Login Screen according to the wireframe.
- **Status:** COMPLETED
- **Updates:** Initialized the project with Material 3 theme using the specified color palette (#20b315, #343434, #e3e3e3, #0e0e0e). Enabled ViewBinding. Implemented Splash Screen with 'RED UVG SUR' and Login Screen matching the wireframe in image_0.jpeg. Configured full edge-to-edge support.
- **Acceptance Criteria:**
  - Material 3 theme applied with brand colors
  - ViewBinding configured
  - Splash Screen displays 'RED UVG SUR' correctly
  - Login UI implemented according to wireframe
  - UI matches design in image_0.jpeg
- **Duration:** 1h 7m 44s

### Task_2_NetworkDataLayer: Configure Retrofit and Moshi to connect with the PHP backend. Define data models for Users, Projects, Likes, and Revisions based on the provided database schema image. Implement the network repository layer.
- **Status:** COMPLETED
- **Updates:** Configured Retrofit and Moshi for the network layer. Defined data models (User, Project, Like, Revision, Carrera) matching the database schema in image_1.png. Created RedUvgApi interface and ProjectRepository with Coroutines support. Project builds successfully.
- **Acceptance Criteria:**
  - Retrofit and Moshi setup
  - Data models match schema in image_1.png
  - API service interface created for projects, users, likes, and comments
  - Project builds successfully
- **Duration:** 1h 2m 15s

### Task_3_SocialFeedSearch: Develop the main Instagram-style feed, the Featured Projects section, and the Search screen with filters (year, career, semester). Implement social interactions: unique likes and a maximum of 3 moderated comments per project.
- **Status:** COMPLETED
- **Updates:** Implemented FeedFragment and SearchFragment. Main feed uses RecyclerView with ViewBinding and Coil for image loading, matching image_0.jpeg. Search screen includes filters for year, career, and semester using Material 3 Chips. Implemented social logic: likes toggle with duplicate prevention and comments limited to 3 per project with Spanish profanity filtering. Added Bottom Navigation for app navigation.
- **Acceptance Criteria:**
  - Main feed displays projects using RecyclerView and ViewBinding
  - Search filters (year, career, semester) functional
  - Likes logic prevents duplicates per user/project
  - Comments limited to 3 per project with Spanish profanity filtering
  - UI matches design in image_0.jpeg
- **Duration:** 1h 9m 3s

### Task_4_ProfilePolishVerify: Implement the User Profile screen. Apply final polish including full edge-to-edge display, fluid animations, rounded borders, and adaptive app icon. Perform a final run to verify stability and alignment with requirements.
- **Status:** COMPLETED
- **Updates:** Final quality check completed. The application is stable and correctly implements the requested features, including the User Profile screen, full edge-to-edge display, fluid animations, rounded borders, and adaptive app icon. Social interactions (likes/comments) and moderation are functional. Requirements for Material 3 and brand colors are met. No crashes or critical issues were found.
- **Acceptance Criteria:**
  - User Profile screen implemented
  - Full Edge-to-Edge display applied
  - Fluid animations and rounded borders (#20b315 accents) integrated
  - Adaptive app icon created
  - App does not crash, build passes, and requirements met
- **Duration:** 1h 9m 24s

