# Googol - Distributed Web Search Engine

A distributed web search engine built with Java RMI, Spring Boot, and WebSockets, inspired by Google's architecture. This academic project demonstrates distributed systems concepts including fault tolerance, replication, parallel processing, and real-time communication.

**Course:** Sistemas Distribuídos 2024/25  
**Project Type:** Distributed Systems Implementation

## 📋 Table of Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Features](#features)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
- [Usage](#usage)
- [API Documentation](#api-documentation)
- [Development](#development)
- [Testing](#testing)

---

## Overview

Googol is a fully distributed search engine that crawls web pages, builds an inverted index, and provides search functionality with relevance ranking. The system is designed with fault tolerance, load balancing, and real-time statistics updates.

### Key Capabilities

- **Web Crawling:** Parallel downloaders fetch and parse HTML pages using JSoup
- **Distributed Indexing:** Index storage barrels with A-M and N-Z partitioning
- **Search Engine:** Full-text search with relevance ranking based on backlinks
- **Real-Time Stats:** WebSocket-powered live statistics dashboard
- **AI Integration:** Gemini API for contextual search result analysis
- **Fault Tolerance:** Automatic failover and retry mechanisms

---

## Architecture

The system consists of four main distributed components:

```
┌──────────────┐      ┌──────────────┐      ┌──────────────┐
│  Downloader  │◄────►│   Gateway    │◄────►│  Web Client  │
│  (Crawler)   │      │  (RMI Hub)   │      │ (Spring Boot)│
└──────────────┘      └──────────────┘      └──────────────┘
                             │
                             ▼
                  ┌──────────────────────┐
                  │   Index Barrels      │
                  │  (Replicated Storage)│
                  │   - Barrel A-M       │
                  │   - Barrel N-Z       │
                  └──────────────────────┘
```

### Component Breakdown

#### 1. **Downloader (Web Crawler)**
- **Location:** `googol/Downloader.java`
- **Function:** Fetches web pages, extracts links and text using JSoup
- **Features:**
  - Parallel page fetching with configurable workers
  - Link extraction and recursive crawling
  - Duplicate URL detection
  - Automatic reconnection to Gateway on failure

#### 2. **Gateway (RMI Coordinator)**
- **Location:** `googol/Gateway.java`
- **Function:** Central coordination hub for all components
- **Responsibilities:**
  - URL queue management
  - Load balancing across barrels
  - Client/Barrel registration and health monitoring
  - Top 10 search terms tracking
  - Real-time statistics aggregation

#### 3. **Index Barrels (Storage Layer)**
- **Location:** `googol/Barrel.java`
- **Function:** Distributed inverted index storage
- **Index Partitioning:**
  - **Barrel A-M:** Words starting with A through M
  - **Barrel N-Z:** Words starting with N through Z
- **Persistence:** Serialized indexes saved to disk
- **Replication:** Multiple barrels can run for redundancy

#### 4. **Client (CLI Interface)**
- **Location:** `googol/Client.java`
- **Function:** Command-line interface for user interaction
- **Operations:**
  - URL insertion (manual or recursive)
  - Multi-term search queries
  - Backlink queries
  - Statistics visualization

#### 5. **Web Application (Phase 2)**
- **Location:** `googol/GoogolApplication.java` (Spring Boot)
- **Function:** Modern web interface with MVC architecture
- **Features:**
  - RESTful search API
  - WebSocket real-time statistics
  - Gemini AI integration for result analysis
  - Responsive Thymeleaf templates

---

## Features

### Core Functionality (Phase 1)

✅ **Manual URL Indexing**  
Add individual URLs to the index via CLI or Web interface

✅ **Recursive Web Crawling**  
Automatically discover and index linked pages up to configurable depth

✅ **Full-Text Search**  
Multi-word query support with AND logic

✅ **Relevance Ranking**  
Results sorted by number of incoming backlinks (PageRank-like)

✅ **Backlink Query**  
Find all pages that link to a specific URL

✅ **Real-Time Statistics**
- Top 10 most searched terms
- Active barrel count
- Average response times per barrel

✅ **Fault Tolerance**
- Automatic reconnection on RMI failures
- Retry logic with exponential backoff
- Barrel redundancy support

### Advanced Features (Phase 2)

✅ **Web Interface**  
Modern Spring Boot application with Thymeleaf

✅ **WebSocket Integration**  
Live statistics updates without page refresh

✅ **AI-Powered Analysis**  
Gemini API generates contextual summaries of search results

✅ **External API Integration**  
Hacker News top stories based on search terms

✅ **Index Persistence**  
Indexes saved to disk and restored on restart

---

## Tech Stack

### Backend
- **Java 21** - Core language
- **Spring Boot 3.2.5** - Web framework
- **Java RMI** - Distributed communication
- **JSoup 1.18.3** - HTML parsing
- **Maven** - Build tool

### Frontend
- **Thymeleaf** - Server-side templating
- **WebSocket (STOMP)** - Real-time communication
- **SockJS** - WebSocket fallback

### External APIs
- **Gemini API** - AI text generation
- **Hacker News API** - News integration

---

## Project Structure

```
SD/Projeto/java/
├── pom.xml                          # Maven dependencies
├── src/main/java/googol/
│   ├── Barrel.java                  # Index storage barrel
│   ├── BarrelInterface.java         # RMI interface
│   ├── BarrelStructure.java         # Barrel metadata
│   ├── Client.java                  # CLI client
│   ├── ClientInterface.java         # RMI interface
│   ├── Downloader.java              # Web crawler
│   ├── DownloaderInterface.java     # RMI interface
│   ├── Gateway.java                 # Central coordinator
│   ├── GatewayInterface.java        # RMI interface
│   ├── GatewayService.java          # Spring service wrapper
│   ├── GoogolApplication.java       # Spring Boot main
│   ├── Page.java                    # Page data structure
│   ├── SystemStats.java             # Statistics aggregation
│   ├── StatsListenerImpl.java       # RMI stats listener
│   ├── StatsWebSocketHandler.java   # WebSocket handler
│   ├── WebSocketConfig.java         # WebSocket config
│   ├── GeminiService.java           # AI integration
│   ├── GeminiController.java        # Gemini endpoint
│   └── MessagingController.java     # WebSocket controller
├── src/main/resources/
│   ├── templates/                   # Thymeleaf templates
│   └── static/                      # CSS/JS assets
└── target/                          # Compiled classes
```

---

## Getting Started

### Prerequisites

- **Java 21+** (JDK with JavaFX if needed)
- **Maven 3.6+**
- **Git**
- (Optional) **Gemini API key** for AI features

### Installation

1. **Clone the repository**
   ```bash
   git clone <your-repo-url>
   cd SD/Projeto/java
   ```

2. **Build the project**
   ```bash
   mvn clean install
   ```

3. **Configure Gateway settings**
   
   Create a `.property_file` in the project root:
   ```properties
   gatewayIP=127.0.0.1
   gatewayPort=1099
   ```

4. **(Optional) Configure Gemini API**
   
   Set environment variable:
   ```bash
   export GEMINI_API_KEY=your_api_key_here
   ```

---

## Usage

### Starting the System

The system requires components to be started in this order:

#### 1. Start the Gateway (RMI Registry)
```bash
mvn exec:java -Dexec.mainClass="googol.Gateway"
```

#### 2. Start Index Barrels (at least one)
```bash
# Barrel 1 (A-M partition)
mvn exec:java -Dexec.mainClass="googol.Barrel" -Dexec.args="127.0.0.1 1100 true false"

# Barrel 2 (N-Z partition)
mvn exec:java -Dexec.mainClass="googol.Barrel" -Dexec.args="127.0.0.1 1101 false true"
```

**Arguments:** `<IP> <Port> <useA_M> <useN_Z>`

#### 3. Start Downloaders (parallel workers)
```bash
# Downloader 1
mvn exec:java -Dexec.mainClass="googol.Downloader"

# Downloader 2
mvn exec:java -Dexec.mainClass="googol.Downloader"
```

#### 4. Start Client (CLI) OR Web Application

**CLI Client:**
```bash
mvn exec:java -Dexec.mainClass="googol.Client" -Dexec.args="127.0.0.1 1102"
```

**Web Application:**
```bash
mvn spring-boot:run
```
Then open: http://localhost:8080

---

### CLI Menu Options

```
=== Menu ===
1 - Insert URLs           # Add pages to index
2 - Search words          # Query the index
3 - Search backlinks      # Find referring pages
4 - Statistics            # View system stats
5 - Exit
```

### Web Interface Features

- **Search Box:** Enter multi-word queries
- **Results Page:** Paginated results with titles, URLs, and snippets
- **Live Stats Panel:** Real-time WebSocket updates
  - Top 10 search terms
  - Active barrels
  - Response times
- **AI Analysis:** Gemini-generated contextual summaries

---

## API Documentation

### RMI Interfaces

#### GatewayInterface

| Method | Parameters | Return | Description |
|--------|-----------|--------|-------------|
| `putNewUrl(String url)` | URL string | void | Add URL to crawl queue |
| `searchResults(String query, int page)` | Query string, page number | `List<String>` | Search index |
| `searchLinks(String url)` | URL string | `List<String>` | Find backlinks |
| `subscribeBarrel(int port, String ip)` | Port, IP | void | Register barrel |
| `getBarrelsList()` | - | `List<String>` | List active barrels |

#### BarrelInterface

| Method | Parameters | Return | Description |
|--------|-----------|--------|-------------|
| `putNew(String url, String title, List<String> links, List<String> words)` | Page metadata | void | Index new page |
| `searchUrls(String word, int page)` | Word, page | `List<String>` | Search for word |
| `searchLinks(String link)` | URL | `List<String>` | Find referring pages |
| `getAllPages()` | - | `List<String>` | List all indexed pages |

### REST Endpoints (Web App)

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/` | GET | Home page with search |
| `/search?q={query}` | GET | Search results |
| `/gemini/generate?prompt={text}` | GET | AI analysis |
| `/my-websocket` | WebSocket | Live stats stream |

---

## Development

### Running Tests

```bash
mvn test
```

### Building for Production

```bash
mvn clean package
java -jar target/googol-1.0-SNAPSHOT.jar
```

### Code Style

- Follow Java naming conventions
- Use JavaDoc for public methods
- Keep RMI interfaces minimal and focused
- Handle RemoteExceptions with retry logic

### Adding New Features

1. Define RMI interface methods
2. Implement in server component
3. Add client-side calls with retry logic
4. Update documentation

---

## Testing

### Manual Testing Scenarios

1. **Basic Search Flow**
   - Start Gateway + Barrel + Downloader
   - Index URL: `https://example.com`
   - Search for "example"
   - Verify results appear

2. **Fault Tolerance**
   - Start system with 2 barrels
   - Kill one barrel during search
   - Verify system continues with remaining barrel

3. **Load Balancing**
   - Start 3+ barrels
   - Insert multiple URLs
   - Check index distribution across barrels

4. **WebSocket Stats**
   - Open web interface
   - Perform searches in CLI
   - Verify stats update in real-time

---

## Troubleshooting

### Common Issues

**RMI Connection Refused**
```
Solution: Ensure Gateway is running first on correct port
Check: .property_file has correct IP and port
```

**ClassNotFoundException**
```
Solution: Rebuild with mvn clean install
Ensure: All RMI interfaces extend Remote
```

**Barrel Not Registering**
```
Solution: Check Gateway logs for connection attempts
Verify: Barrel IP/port not already in use
```

**WebSocket Not Connecting**
```
Solution: Ensure Spring Boot app is running
Check: Browser console for STOMP errors
```

---

## Distributed Systems Concepts Demonstrated

- **RMI (Remote Method Invocation):** Inter-component communication
- **Reliable Multicast:** Barrel synchronization (via Gateway)
- **Fault Tolerance:** Retry logic, health checks, failover
- **Load Balancing:** Round-robin barrel selection
- **Data Partitioning:** A-M / N-Z index splitting
- **Parallel Processing:** Multi-threaded downloaders
- **Real-Time Streaming:** WebSocket statistics
- **Eventual Consistency:** Delayed index updates acceptable

---

## Future Enhancements

- [ ] Implement true PageRank algorithm
- [ ] Add Elasticsearch for faster full-text search
- [ ] Docker containerization for easier deployment
- [ ] Kubernetes orchestration for auto-scaling
- [ ] Distributed hash table (DHT) for index partitioning
- [ ] Redis caching layer
- [ ] OAuth authentication for web interface
- [ ] RESTful API with Swagger documentation

---

## Contributing

This is an academic project. Contributions are limited to course team members.

For questions or issues, please contact the development team.

---

## License

Academic project for Sistemas Distribuídos 2024/25.  
See [LICENSE](../LICENSE) for details.

---

## Acknowledgments

- **JSoup** - HTML parsing library
- **Spring Boot** - Web framework
- **Google Search Architecture** - Inspiration for distributed design
- **Course Instructors** - Sistemas Distribuídos teaching staff

---

**Built with ☕ and distributed systems magic**
