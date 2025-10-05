# FreeSWITCH CLI Wrapper

A Spring Boot REST API application that provides web services for managing FreeSWITCH conference rooms via `fs_cli` commands.

## Features

- Get list of participants in a conference room
- Mute/unmute participants
- Kick participants from conference
- Close conference room for all participants

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher
- FreeSWITCH installed with `fs_cli` available
- FreeSWITCH Event Socket Layer (ESL) configured

## Configuration

Update `src/main/resources/application.yml` with your FreeSWITCH configuration:

```yaml
freeswitch:
  cli-path: /usr/local/freeswitch/bin/fs_cli  # Path to fs_cli executable
  host: localhost                              # FreeSWITCH host
  port: 8021                                   # ESL port
  password: ClueCon                            # ESL password
  timeout: 30000                               # Command timeout in milliseconds
```

## Building the Application

```bash
mvn clean package
```

## Running the Application

```bash
mvn spring-boot:run
```

Or run the JAR:

```bash
java -jar target/fs-cli-wrapper-1.0.0.jar
```

The application will start on port 8080 by default.

## API Endpoints

### Health Check
```
GET /api/conference/health
```

### Get Conference Participants
```
GET /api/conference/{conferenceName}/participants
```

**Response:**
```json
{
  "success": true,
  "message": "Successfully retrieved participants",
  "data": {
    "conferenceName": "3000",
    "participantCount": 2,
    "participants": [
      {
        "id": "1",
        "uuid": "abc-123-def",
        "callerIdName": "John Doe",
        "callerIdNumber": "1001",
        "muted": false,
        "deaf": false,
        "joinTime": null
      }
    ]
  }
}
```

### Mute/Unmute Participant
```
POST /api/conference/mute
Content-Type: application/json

{
  "conferenceName": "3000",
  "participantId": "1",
  "mute": true
}
```

**Response:**
```json
{
  "success": true,
  "message": "Participant muted successfully"
}
```

### Kick Participant
```
POST /api/conference/kick
Content-Type: application/json

{
  "conferenceName": "3000",
  "participantId": "1"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Participant kicked successfully"
}
```

### Close Conference
```
POST /api/conference/{conferenceName}/close
```

**Response:**
```json
{
  "success": true,
  "message": "Conference closed successfully"
}
```

## Example Usage with cURL

### Get participants
```bash
curl http://localhost:8080/api/conference/3000/participants
```

### Mute a participant
```bash
curl -X POST http://localhost:8080/api/conference/mute \
  -H "Content-Type: application/json" \
  -d '{"conferenceName":"3000","participantId":"1","mute":true}'
```

### Unmute a participant
```bash
curl -X POST http://localhost:8080/api/conference/mute \
  -H "Content-Type: application/json" \
  -d '{"conferenceName":"3000","participantId":"1","mute":false}'
```

### Kick a participant
```bash
curl -X POST http://localhost:8080/api/conference/kick \
  -H "Content-Type: application/json" \
  -d '{"conferenceName":"3000","participantId":"1"}'
```

### Close conference
```bash
curl -X POST http://localhost:8080/api/conference/3000/close
```

## Error Handling

The API returns standardized error responses:

```json
{
  "success": false,
  "message": "Error description",
  "data": null
}
```

## Project Structure

```
src/
├── main/
│   ├── java/com/freeswitch/cli/
│   │   ├── config/          # Configuration classes
│   │   ├── controller/      # REST controllers
│   │   ├── dto/             # Data transfer objects
│   │   ├── exception/       # Exception handling
│   │   ├── service/         # Business logic
│   │   └── FreeSwitchCliApplication.java
│   └── resources/
│       └── application.yml  # Application configuration
└── test/
    └── java/                # Test classes
```

## License

MIT
