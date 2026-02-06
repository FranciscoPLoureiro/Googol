# Quick Start Guide

Get Googol running in under 5 minutes!

## Prerequisites Check

```bash
# Verify Java 21+
java -version

# Verify Maven
mvn -version
```

## 1. Clone & Build

```bash
cd SD/Projeto/java
mvn clean install
```

**Expected output:** `BUILD SUCCESS`

## 2. Create Configuration File

Create `.property_file` in `java/` directory:

```properties
gatewayIP=127.0.0.1
gatewayPort=1099
```

## 3. Start Components (4 Terminals)

### Terminal 1: Gateway
```bash
cd java
mvn exec:java -Dexec.mainClass="googol.Gateway"
```
**Wait for:** `Gateway is running on port 1099`

### Terminal 2: Barrel
```bash
cd java
mvn exec:java -Dexec.mainClass="googol.Barrel" -Dexec.args="127.0.0.1 1100 true true"
```
**Wait for:** `Barrel registered with gateway`

### Terminal 3: Downloader
```bash
cd java
mvn exec:java -Dexec.mainClass="googol.Downloader"
```
**Wait for:** `Downloader is running...`

### Terminal 4: Client
```bash
cd java
mvn exec:java -Dexec.mainClass="googol.Client" -Dexec.args="127.0.0.1 1102"
```
**Wait for:** Menu appears

## 4. Test the System

In the Client terminal:

```
=== Menu ===
1 - Insert URLs
2 - Search words
3 - Search backlinks
4 - Statistics
5 - Exit

Choice: 1
```

Enter test URL:
```
https://example.com
1
```

Wait for indexing to complete, then search:
```
Choice: 2
Enter search term: example
```

## 5. Optional: Web Interface

Instead of Terminal 4 (Client), run:

```bash
cd java
mvn spring-boot:run
```

Open browser: **http://localhost:8080**

## Troubleshooting

**"Address already in use"**
- Kill existing Java processes:
  ```bash
  # Windows
  taskkill /F /IM java.exe
  
  # macOS/Linux
  pkill -9 java
  ```

**"Gateway not found"**
- Ensure `.property_file` exists
- Verify Gateway started successfully
- Check firewall isn't blocking port 1099

**"No barrels available"**
- Start at least one barrel before downloader
- Check barrel logs for errors

## Next Steps

- Read [README.md](README.md) for detailed architecture
- Check [CONTRIBUTING.md](CONTRIBUTING.md) for development guidelines

---
