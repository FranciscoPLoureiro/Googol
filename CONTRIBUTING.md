# Contributing to Googol

Thank you for your interest in contributing to the Googol Distributed Search Engine project!

## Project Context

This is an **academic project** for the Sistemas Distribuídos (Distributed Systems) course at IST. Contributions are currently limited to enrolled team members.

## Development Workflow

### 1. Branch Strategy

- `main` - Stable, production-ready code
- `dev` - Integration branch for ongoing development
- `feature/*` - Individual feature branches
- `fix/*` - Bug fix branches

### 2. Making Changes

1. **Create a feature branch**
   ```bash
   git checkout dev
   git pull origin dev
   git checkout -b feature/your-feature-name
   ```

2. **Make your changes**
   - Follow Java code conventions
   - Add JavaDoc comments for public methods
   - Test RMI interfaces thoroughly

3. **Commit with meaningful messages**
   ```bash
   git add .
   git commit -m "feat: Add barrel health monitoring"
   ```

4. **Push and create Pull Request**
   ```bash
   git push origin feature/your-feature-name
   ```
   Then create a PR to `dev` branch on GitHub/GitLab

### 3. Commit Message Convention

Use conventional commits format:

- `feat:` - New feature
- `fix:` - Bug fix
- `docs:` - Documentation changes
- `refactor:` - Code restructuring
- `test:` - Adding tests
- `chore:` - Maintenance tasks

**Examples:**
```
feat: Add WebSocket live statistics
fix: Handle RMI connection timeout in Gateway
docs: Update README with deployment instructions
refactor: Extract retry logic to utility class
```

## Code Style Guidelines

### Java Conventions

```java
// Class names: PascalCase
public class BarrelManager { }

// Method names: camelCase
public void indexDocument() { }

// Constants: UPPER_SNAKE_CASE
private static final int MAX_RETRIES = 3;

// Interfaces: End with "Interface"
public interface GatewayInterface extends Remote { }
```

### RMI Best Practices

1. **Always extend Remote in interfaces**
   ```java
   public interface MyInterface extends Remote {
       void myMethod() throws RemoteException;
   }
   ```

2. **Handle RemoteException in every RMI call**
   ```java
   try {
       barrel.putNew(url, title, links, words);
   } catch (RemoteException e) {
       // Implement retry logic
       retryRemoteCall(() -> barrel.putNew(url, title, links, words));
   }
   ```

3. **Use retry mechanisms**
   ```java
   private <T> T retryRemoteCall(Callable<T> remoteCall, String errorMessage) {
       for (int i = 0; i < MAX_RETRIES; i++) {
           try {
               return remoteCall.call();
           } catch (Exception e) {
               if (i == MAX_RETRIES - 1) throw e;
               Thread.sleep(1000 * (i + 1));
           }
       }
       return null;
   }
   ```

### Documentation

- **JavaDoc for public methods:**
  ```java
  /**
   * Searches for pages containing the specified word.
   * 
   * @param word The search term to look for
   * @param page The page number for pagination (0-indexed)
   * @return List of URLs matching the search term
   * @throws RemoteException If RMI communication fails
   */
  public List<String> searchUrls(String word, int page) throws RemoteException {
      // implementation
  }
  ```

- **Comments for complex logic:**
  ```java
  // Partition index based on first letter (A-M vs N-Z)
  if (word.charAt(0) >= 'A' && word.charAt(0) <= 'M') {
      return indexWordsA_M.get(word);
  }
  ```

## Testing Your Changes

### Manual Testing Checklist

Before submitting a PR, verify:

- [ ] All components start without errors
- [ ] Gateway registers barrels correctly
- [ ] Downloaders can fetch and parse pages
- [ ] Search returns relevant results
- [ ] Statistics update in real-time (WebSocket)
- [ ] System recovers from component failures
- [ ] No RMI registry conflicts

### Test Commands

```bash
# Build and run tests
mvn clean test

# Integration test (manual)
# 1. Start Gateway
mvn exec:java -Dexec.mainClass="googol.Gateway"

# 2. Start Barrel
mvn exec:java -Dexec.mainClass="googol.Barrel" -Dexec.args="127.0.0.1 1100 true false"

# 3. Start Downloader
mvn exec:java -Dexec.mainClass="googol.Downloader"

# 4. Test search
mvn exec:java -Dexec.mainClass="googol.Client" -Dexec.args="127.0.0.1 1102"
```

## Pull Request Process

1. **Ensure your PR:**
   - Has a clear title describing the change
   - References any related issues
   - Includes test results (manual or automated)
   - Updates documentation if needed

2. **PR Template:**
   ```markdown
   ## Description
   Brief explanation of what this PR does
   
   ## Changes Made
   - Added barrel health monitoring
   - Implemented exponential backoff for retries
   
   ## Testing
   - Tested with 3 barrels
   - Verified failover when barrel crashes
   
   ## Checklist
   - [ ] Code follows project conventions
   - [ ] JavaDoc added for public methods
   - [ ] Tested manually with all components
   - [ ] No RMI registry conflicts
   ```

3. **Review process:**
   - At least 1 team member must review
   - Address all review comments
   - Rebase if needed: `git rebase dev`

## Project-Specific Guidelines

### RMI Components

- **Never call `System.exit()` in RMI methods** - it kills the entire JVM
- **Use `UnicastRemoteObject.unexportObject()` for clean shutdown**
- **Bind to registry with unique names** - avoid conflicts

### Distributed Systems Considerations

- **Assume network can fail at any time**
- **Implement idempotent operations** where possible
- **Use timeout values** for all remote calls
- **Log all distributed events** for debugging

### Performance

- **Avoid blocking operations** in RMI methods
- **Use thread pools** for parallel processing
- **Batch updates** to indexes when possible
- **Consider caching** frequently accessed data
