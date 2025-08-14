# Elite Poker Server

A Spring Boot-based poker server providing real-time multiplayer poker gaming with WebSocket communication, JWT authentication, and comprehensive game management.

## 🚀 Features

### **Core Gaming**
- **Real-time Multiplayer Poker** - Support for Texas Hold'em, Omaha, and Pineapple
- **WebSocket Communication** - Real-time game updates and player actions
- **Game State Management** - Comprehensive game flow and state tracking
- **Player Management** - Seat management, buy-ins, and cash-outs

### **Authentication & Security**
- **JWT Token Authentication** - Secure user sessions
- **Device Tracking** - Multi-device login management with timeout controls
- **XOR Encryption** - App signature validation for enhanced security
- **Role-based Access Control** - User, Manager, and Admin roles

### **Technical Features**
- **Spring Boot 2.2.6** - Modern Java framework
- **WebSocket Support** - STOMP over WebSocket with SockJS fallback
- **MySQL Database** - Persistent game state and user data
- **Maven Build System** - Dependency management and build automation

## 🛠️ Technical Requirements

- **Java**: JDK 8 or higher
- **Spring Boot**: 2.2.6.RELEASE
- **Database**: MySQL 5.7+
- **Maven**: 3.6+
- **Port**: 8080 (configurable)

## 🔧 Setup & Configuration

### **Prerequisites**
1. Java JDK 8+ installed
2. MySQL server running
3. Maven 3.6+ installed
4. Git for version control

### **Installation**

1. **Clone the repository**
   ```bash
   git clone https://github.com/snirs/elite-server.git
   cd elite-server
   ```

2. **Database Setup**
   ```sql
   CREATE DATABASE elite_poker_08;
   USE elite_poker_08;
   -- Run the SQL scripts from sql_scripts/ directory
   ```

3. **Configuration**
   - Copy `application-dev.yml.example` to `application-dev.yml`
   - Update database connection details
   - Configure JWT secret and other settings

4. **Build and Run**
   ```bash
   mvn clean compile
   mvn spring-boot:run -Dspring.profiles.active=dev
   ```

### **Environment Configuration**

The server uses Spring profiles for different environments:
- **dev**: Development configuration with debug logging
- **prod**: Production configuration with optimized settings

## 📁 Project Structure

```
src/
├── main/
│   ├── java/
│   │   └── com/spear/avipoker/
│   │       ├── config/           # Configuration classes
│   │       ├── domain/           # Entity classes
│   │       ├── repository/       # Data access layer
│   │       ├── service/          # Business logic
│   │       ├── web/rest/         # REST API controllers
│   │       └── security/         # Security configuration
│   ├── resources/
│   │   ├── config/              # Configuration files
│   │   └── sql_scripts/         # Database initialization
│   └── webapp/                  # Web resources
└── test/                        # Test classes
```

## 🔌 API Endpoints

### **Authentication**
- `POST /api/authenticate` - User login with JWT token response

### **User Management**
- `GET /api/users` - Get user information
- `POST /api/users` - Create new user
- `PUT /api/users/{id}` - Update user

### **Game Management**
- `GET /api/tables` - Get available poker tables
- `POST /api/tables/{id}/join` - Join a poker table
- `POST /api/tables/{id}/leave` - Leave a poker table

### **WebSocket Endpoints**
- `/my-ws` - SockJS-enabled WebSocket endpoint
- `/my-ws-direct` - Direct WebSocket endpoint (no SockJS)

## 🌐 WebSocket Configuration

### **Connection Details**
- **Protocol**: STOMP over WebSocket
- **Authentication**: JWT token via cookie header or query parameter
- **Message Format**: JSON

### **Message Types**
- Game state updates
- Player actions (bet, fold, call, raise)
- Chat messages
- System notifications

## 🔐 Security Features

### **JWT Authentication**
- Token-based authentication
- Configurable expiration times
- Secure token validation

### **Device Tracking**
- Prevents simultaneous logins
- Configurable timeout periods
- Device ID validation

### **App Signature Validation**
- XOR encryption for app verification
- Time-based signature validation
- Enhanced security for mobile clients

## 📊 Database Schema

### **Core Tables**
- `jhi_user` - User accounts and authentication
- `jhi_authority` - User roles and permissions
- `user_manager` - Manager-player relationships
- `manager_week` - Weekly manager balance tracking
- `user_week` - Weekly player balance tracking

### **Game Tables**
- `casino_table` - Poker table definitions
- `game` - Active game sessions
- `player` - Player game state
- `user_activity` - Login and device tracking

## 🚨 Troubleshooting

### **Common Issues**

1. **Port 8080 already in use**
   ```bash
   lsof -i :8080
   kill -9 <PID>
   ```

2. **Database connection failed**
   - Verify MySQL is running
   - Check database credentials in `application-dev.yml`
   - Ensure database exists and is accessible

3. **WebSocket connection issues**
   - Check JWT token validity
   - Verify WebSocket endpoint configuration
   - Check firewall/network settings

4. **Compilation errors**
   ```bash
   mvn clean compile
   # Check Java version compatibility
   java -version
   ```

## 📝 Development Notes

### **Recent Fixes**
- **WebSocket Stability**: Added direct WebSocket endpoint without SockJS
- **Authentication**: Improved JWT token handling in WebSocket handshake
- **Error Handling**: Enhanced error logging and user feedback

### **Known Issues**
- Occasional WebSocket disconnections (monitoring)
- Card visibility issues in Unity client (investigation needed)

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Test thoroughly
5. Submit a pull request

## 📄 License

This project is proprietary software. All rights reserved.

## 📞 Support

For technical support or questions, please contact the development team.

---

**Elite Poker Pro** - Professional poker gaming platform