# LeetQuery Mobile App

A comprehensive mobile application for practicing LeetCode-style programming problems with offline support, real-time collaboration, and progress tracking.

## 📱 Project Structure

```
leetquery-mobile/
├── app/                    # Android app (Kotlin, Jetpack Compose)
├── leetquery-backend/      # Spring Boot backend (Java)
├── gradle/                 # Gradle build configuration
├── docs/                   # Documentation
│   ├── PRD.md             # Product Requirements Document
│   └── schema.sql         # Database schema
├── scripts/               # Build and utility scripts
├── .env.example           # Environment variables template
├── .editorconfig          # Editor configuration
├── .gitignore             # Git ignore rules
└── VERSION                # Current version
```

## 🚀 Quick Start

### Prerequisites
- **Java 11+** (for backend)
- **Android SDK 21+** (API 21+)
- **PostgreSQL 14+**
- **Gradle 7.0+**
- **Git**

### Setup Local Environment

1. **Clone the repository**
   ```bash
   git clone https://github.com/yourusername/leetquery-mobile.git
   cd leetquery-mobile
   ```

2. **Set up environment variables**
   ```bash
   cp .env.example .env
   # Edit .env with your local configuration
   ```

3. **Start PostgreSQL**
   ```bash
   # Docker (recommended)
   docker run --name leetquery-db -e POSTGRES_PASSWORD=password -e POSTGRES_DB=leetquery -p 5432:5432 -d postgres:14

   # Or install PostgreSQL locally and create database
   psql -U postgres -c "CREATE DATABASE leetquery;"
   ```

4. **Run Backend**
   ```bash
   cd leetquery-backend
   ./mvnw spring-boot:run
   ```

5. **Run Android App**
   ```bash
   ./gradlew :app:assembleDebug
   ./gradlew :app:installDebug  # Install on emulator/device
   ```

## 📦 Build

### Backend Build
```bash
cd leetquery-backend

# Build JAR
./mvnw clean package

# Run tests
./mvnw test

# Run with Maven
./mvnw spring-boot:run

# View available commands
./mvnw help
```

### Android Build
```bash
# Build Debug APK
./gradlew :app:assembleDebug

# Build Release APK (requires signing)
./gradlew :app:assembleRelease

# Run tests
./gradlew test

# Check APK size
./gradlew :app:bundleRelease
```

## 🗄️ Database

### PostgreSQL Setup
```bash
# Connect to database
psql -U leetquery -d leetquery

# Run migrations (automatically on startup)
./mvnw flyway:migrate

# Check migration status
./mvnw flyway:info
```

### Database Schema
See [docs/schema.sql](docs/schema.sql) for complete schema definition.

## 🧪 Testing

### Backend Tests
```bash
./mvnw test                    # Run all tests
./mvnw test -Dtest=TestClass  # Run specific test
./mvnw verify                  # Run with coverage
```

### Android Tests
```bash
./gradlew test                 # Unit tests
./gradlew connectedAndroidTest # Instrumented tests
```

## 📋 Development Workflow

1. Create feature branch: `git checkout -b feature/your-feature`
2. Make changes and commit: `git commit -am "Description"`
3. Push to branch: `git push origin feature/your-feature`
4. Submit pull request
5. After approval, merge to main

## 🔧 Configuration

### Backend Configuration (`application.properties`)
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/leetquery
spring.datasource.username=leetquery
spring.datasource.password=your_password
server.port=8080
```

### Android Configuration (`BuildConfig`)
- API Base URL can be changed via build variants
- Debug vs Release configurations in `build.gradle`

## 📚 Documentation

- [Product Requirements Document](docs/PRD.md)
- [Production Readiness Plan](../planning/LeetQuery_Production_Readiness_Plan.md)
- [Execution Timeline](../planning/Detailed_Execution_Timeline.md)
- [Feature Checklist](../planning/Quick_Reference_Checklist.md)

## 🔐 Security

- JWT-based authentication (see [Cluster 3](../planning/LeetQuery_Production_Readiness_Plan.md#cluster-3-authentication--authorization-system))
- Password encryption with BCrypt
- Input validation on all endpoints
- Rate limiting enabled
- HTTPS enforced in production

## 📊 Architecture

### Backend
- **Framework:** Spring Boot 2.x
- **Database:** PostgreSQL with Flyway
- **Authentication:** JWT tokens
- **API:** RESTful with proper error handling

### Android
- **Language:** Kotlin
- **UI Framework:** Jetpack Compose
- **Architecture:** MVVM with Repository pattern
- **Networking:** Retrofit + OkHttp
- **Local Database:** Room
- **Offline Support:** WorkManager for background sync

## 🐛 Troubleshooting

### Backend won't start
- Check PostgreSQL is running: `psql -U postgres`
- Verify database exists: `psql -U postgres -l | grep leetquery`
- Check application.properties for correct database URL

### Android build fails
- Update Android SDK: `sdkmanager --update`
- Clear Gradle cache: `./gradlew clean`
- Ensure Java version is 11+: `java -version`

### Tests failing
- Backend: `./mvnw clean test`
- Android: `./gradlew cleanTest test`
- Check database migrations ran: `./mvnw flyway:info`

## 📝 Environment Variables

See `.env.example` for all available configuration options:
- `BACKEND_URL` - API endpoint
- `DATABASE_URL` - PostgreSQL connection
- `JWT_SECRET` - Token signing key
- `LOG_LEVEL` - Logging verbosity

## 🤝 Contributing

1. Follow the code style defined in `.editorconfig`
2. Write tests for new features
3. Update documentation as needed
4. Run full test suite before submitting PR

## 📜 License

This project is private and confidential.

## 📞 Support

For issues or questions:
- Create a GitHub issue
- Contact the development team
- Check documentation in `/docs`

---

**Version:** See [VERSION](VERSION) file

**Last Updated:** February 13, 2026
