# Architecture Documentation

## System Overview

Googol is a distributed web search engine inspired by Google's original architecture, implementing core distributed systems concepts.

## Component Diagram

```
┌─────────────────────────────────────────────────────────────┐
│                     Web Browser/CLI Client                   │
└────────────────────────────┬────────────────────────────────┘
                             │ HTTP/RMI
                             ▼
┌─────────────────────────────────────────────────────────────┐
│                      Spring Boot Web App                     │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │ Controllers  │  │  WebSocket   │  │ Gemini API   │      │
│  │   (REST)     │  │   Handler    │  │  Service     │      │
│  └──────┬───────┘  └──────┬───────┘  └──────────────┘      │
│         │                  │                                 │
│         └──────────┬───────┘                                 │
└────────────────────┼─────────────────────────────────────────┘
                     │ RMI Calls
                     ▼
┌─────────────────────────────────────────────────────────────┐
│                        Gateway (RMI Hub)                     │
│  ┌──────────────────────────────────────────────────────┐  │
│  │  • URL Queue Management (BlockingQueue)              │  │
│  │  • Barrel Registry & Health Monitoring               │  │
│  │  • Load Balancing (Round-Robin)                      │  │
│  │  • Top 10 Search Terms Tracking                      │  │
│  │  • Statistics Aggregation                            │  │
│  └──────────────────────────────────────────────────────┘  │
└──────────┬─────────────────────┬─────────────────┬──────────┘
           │                     │                 │
           │ RMI                 │ RMI             │ RMI
           ▼                     ▼                 ▼
┌──────────────────┐  ┌──────────────────┐  ┌──────────────────┐
│   Downloader 1   │  │   Downloader 2   │  │   Downloader N   │
│  ┌────────────┐  │  │  ┌────────────┐  │  │  ┌────────────┐  │
│  │  JSoup     │  │  │  │  JSoup     │  │  │  │  JSoup     │  │
│  │  Parser    │  │  │  │  Parser    │  │  │  │  Parser    │  │
│  └────────────┘  │  │  └────────────┘  │  │  └────────────┘  │
└──────────┬───────┘  └──────────┬───────┘  └──────────┬───────┘
           │                     │                      │
           │ Parsed Data         │ Parsed Data          │
           └─────────────┬───────┴──────────────────────┘
                         │ RMI putNew()
                         ▼
        ┌────────────────────────────────────────┐
        │       Index Storage Barrels            │
        │  ┌──────────────┐  ┌──────────────┐   │
        │  │  Barrel A-M  │  │  Barrel N-Z  │   │
        │  │  ─────────── │  │  ─────────── │   │
        │  │  Inverted    │  │  Inverted    │   │
        │  │  Index:      │  │  Index:      │   │
        │  │  Map<String, │  │  Map<String, │   │
        │  │  List<Page>> │  │  List<Page>> │   │
        │  │              │  │              │   │
        │  │  Pages:      │  │  Pages:      │   │
        │  │  List<Page>  │  │  List<Page>  │   │
        │  └──────────────┘  └──────────────┘   │
        └────────────────────────────────────────┘
                         │
                         │ Persistence
                         ▼
        ┌────────────────────────────────────────┐
        │  Disk Storage (.ser files)             │
        │  • indexesA_M.ser                      │
        │  • pagesA_M.ser                        │
        │  • indexesN_Z.ser                      │
        │  • pagesN_Z.ser                        │
        └────────────────────────────────────────┘
```

## Data Flow

### 1. URL Indexing Flow

```
User/Client
    │
    │ putNewUrl("https://example.com")
    ▼
Gateway (URL Queue)
    │
    │ takeNext() - blocking call
    ▼
Downloader
    │
    │ 1. HTTP GET request
    │ 2. Parse HTML with JSoup
    │ 3. Extract: title, links, text
    ▼
Barrel Selection (Round-Robin)
    │
    │ putNew(url, title, links, words)
    ▼
Barrel (Indexing)
    │
    │ 1. Determine partition (A-M or N-Z)
    │ 2. Update inverted index
    │ 3. Store page metadata
    │ 4. Update backlinks
    │ 5. Serialize to disk
    ▼
Index Storage
```

### 2. Search Query Flow

```
User Query: "distributed systems"
    │
    ▼
Gateway
    │
    │ Split into words: ["distributed", "systems"]
    ▼
Barrel Selection
    │
    │ "distributed" → Barrel A-M
    │ "systems" → Barrel N-Z
    ▼
Parallel Barrel Queries
    │
    │ searchUrls("distributed", page)
    │ searchUrls("systems", page)
    ▼
Intersection of Results
    │
    │ Find pages containing ALL words
    ▼
Relevance Ranking
    │
    │ Sort by backlink count (PageRank-like)
    ▼
Pagination
    │
    │ Return 10 results per page
    ▼
Client Display
```

## Data Structures

### Page Class

```java
public class Page implements Serializable {
    private String url;           // Page URL
    private String title;         // Page title
    private List<String> links;   // Outgoing links
    private int backlinkCount;    // Incoming links (relevance)
    private String snippet;       // Text preview
}
```

### Inverted Index Structure

```java
// Barrel A-M
Map<String, List<Page>> indexWordsA_M = new HashMap<>();

// Example:
// "apple" → [Page1, Page5, Page12]
// "algorithm" → [Page2, Page8]
// "distributed" → [Page3, Page7, Page15]
```

### URL Queue (Gateway)

```java
private BlockingQueue<String> urlQueue = new LinkedBlockingQueue<>();

// Thread-safe queue for downloaders
// Blocks on takeNext() if empty
```

## Communication Patterns

### RMI Interface Examples

**GatewayInterface:**
```java
public interface GatewayInterface extends Remote {
    void putNewUrl(String url) throws RemoteException;
    String takeNext() throws RemoteException;  // Blocking
    List<String> searchResults(String query, int page) throws RemoteException;
    void subscribeBarrel(int port, String ip) throws RemoteException;
}
```

**BarrelInterface:**
```java
public interface BarrelInterface extends Remote {
    void putNew(String url, String title, List<String> links, List<String> words) throws RemoteException;
    List<String> searchUrls(String word, int page) throws RemoteException;
    List<String> searchLinks(String link) throws RemoteException;
}
```

## Fault Tolerance Mechanisms

### 1. Retry Logic (All Components)

```java
private <T> T retryRemoteCall(Callable<T> remoteCall, String errorMessage) {
    for (int i = 0; i < MAX_RETRIES; i++) {
        try {
            return remoteCall.call();
        } catch (Exception e) {
            if (i < MAX_RETRIES - 1) {
                Thread.sleep(1000 * (i + 1));  // Exponential backoff
            } else {
                throw e;
            }
        }
    }
}
```

### 2. Barrel Redundancy

- Multiple barrels can store same partition (A-M or N-Z)
- Gateway load-balances across available barrels
- If one barrel fails, Gateway removes it from active set

### 3. Component Recovery

**Gateway Failure:**
- Downloaders retry connection with exponential backoff
- Barrels wait for Gateway to come back online

**Barrel Failure:**
- Gateway detects via health checks
- Removes failed barrel from rotation
- Continues with remaining barrels

**Downloader Failure:**
- No impact on system (stateless workers)
- Other downloaders continue processing queue

## Scalability Considerations

### Horizontal Scaling

**Add more Downloaders:**
```bash
# Terminal 1
mvn exec:java -Dexec.mainClass="googol.Downloader"

# Terminal 2
mvn exec:java -Dexec.mainClass="googol.Downloader"

# Terminal N
mvn exec:java -Dexec.mainClass="googol.Downloader"
```
→ Linear increase in crawling throughput

**Add more Barrels:**
```bash
# Barrel 1 (A-M)
mvn exec:java -Dexec.mainClass="googol.Barrel" -Dexec.args="127.0.0.1 1100 true false"

# Barrel 2 (N-Z)
mvn exec:java -Dexec.mainClass="googol.Barrel" -Dexec.args="127.0.0.1 1101 false true"

# Barrel 3 (A-M replica)
mvn exec:java -Dexec.mainClass="googol.Barrel" -Dexec.args="127.0.0.1 1102 true false"
```
→ Increased search throughput and redundancy

### Bottlenecks

**Gateway (Single Point of Failure):**
- Current design: single Gateway instance
- Future improvement: Gateway cluster with leader election

**Disk I/O (Barrel persistence):**
- Serialization blocks on write
- Future improvement: Async I/O, database backend

## Performance Optimizations

### 1. Parallel Processing

- Multiple downloaders work concurrently
- Each downloader handles one URL at a time
- Bounded by network I/O, not CPU

### 2. Index Partitioning

- A-M vs N-Z split reduces search space by ~50%
- Allows parallel search across partitions
- Future: Further partition by hash (consistent hashing)

### 3. Caching (Future Enhancement)

- Cache frequent search queries in Gateway
- LRU eviction policy
- Reduces barrel load for popular searches

## Distributed Systems Concepts Applied

| Concept | Implementation |
|---------|----------------|
| **RPC/RMI** | All inter-component communication |
| **Reliable Multicast** | Barrel synchronization via Gateway broadcast |
| **Fault Tolerance** | Retry logic, health checks, barrel redundancy |
| **Load Balancing** | Round-robin barrel selection |
| **Data Partitioning** | A-M / N-Z index split |
| **Parallel Processing** | Multi-threaded downloaders |
| **Eventual Consistency** | Index updates propagate asynchronously |
| **CAP Theorem** | Favors Availability over Consistency (AP system) |

---

**For more details, see:** [README.md](README.md)
