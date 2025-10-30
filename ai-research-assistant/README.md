# AI Research Assistant

Intelligent research assistant using the Adentic Framework with web search capabilities.

## Features

- **Web Search Integration**: Leverages DuckDuckGo for privacy-focused web searches
- **Reactive Processing**: Built on Project Reactor for non-blocking operations
- **Intelligent Analysis**: Extracts key findings and generates summaries
- **Configurable**: Adjustable search parameters and result limits

## Architecture

```
ResearchAssistantApp
    ├── ResearchAgent (orchestrates research workflow)
    │   ├── WebSearchTool (adentic-boot tool)
    │   └── Analysis Logic
    └── ResearchConfig (configuration)
```

## Usage

### Build and Run

```bash
# Build
mvn clean package -DskipTests

# Run
java -jar target/ai-research-assistant-1.0.0-SNAPSHOT.jar
```

### Programmatic Usage

```java
// Initialize
ResearchConfig config = new ResearchConfig();
ResearchAgent agent = new ResearchAgent(config);

// Create query
ResearchQuery query = ResearchQuery.builder()
    .topic("quantum computing applications")
    .maxResults(5)
    .includeWebSearch(true)
    .build();

// Execute research
Mono<ResearchResult> resultMono = agent.research(query);

// Process results
resultMono.subscribe(result -> {
    System.out.println("Summary: " + result.getSummary());
    result.getKeyFindings().forEach(System.out::println);
});
```

## Example Output

```
================================================================================
RESEARCH RESULTS
================================================================================

Summary:
Research on 'quantum computing applications in cryptography': Found 42 results.
Analysis shows 5 key findings from top sources. Results include information
from authoritative sources covering various aspects of the topic.

--------------------------------------------------------------------------------
Key Findings:
--------------------------------------------------------------------------------
1. Quantum computing poses significant challenges to current cryptographic...
2. Post-quantum cryptography algorithms are being developed by NIST...
3. Quantum key distribution (QKD) provides theoretically secure communication...
4. Major tech companies are investing in quantum-resistant encryption...
5. Hybrid approaches combining classical and quantum methods show promise...

--------------------------------------------------------------------------------
Sources:
--------------------------------------------------------------------------------
1. NIST Post-Quantum Cryptography - https://csrc.nist.gov/...
2. IBM Quantum Computing - https://www.ibm.com/quantum/...
3. Nature: Quantum Cryptography - https://www.nature.com/...
...

--------------------------------------------------------------------------------
Processing Time: 1243 ms
Timestamp: 2025-10-25T12:45:30.123Z
================================================================================
```

## Configuration

### Search Parameters

```java
ResearchQuery query = ResearchQuery.builder()
    .topic("your research topic")
    .maxResults(10)              // Maximum search results
    .includeWebSearch(true)      // Enable/disable web search
    .useCaching(true)            // Enable result caching
    .build();
```

### Web Search Provider

Modify `ResearchConfig.java` to change search provider:

```java
WebSearchConfig searchConfig = WebSearchConfig.builder()
    .provider(SearchProvider.DUCKDUCKGO)  // Currently supported
    .maxResults(10)
    .timeout(30000)  // 30 seconds
    .build();
```

## Technologies Used

- **Adentic Framework**: Core agent framework
- **Adentic Boot**: Tool integrations (WebSearch)
- **Project Reactor**: Reactive programming
- **Lombok**: Boilerplate reduction
- **SLF4J + Logback**: Logging

## Future Enhancements

1. **LLM Integration**: Add GPT/Claude for advanced analysis
2. **RAG (Retrieval Augmented Generation)**: Combine search with LLM context
3. **Vector Database**: Store and retrieve research history
4. **Multi-Source Search**: Integrate multiple search engines
5. **Citation Management**: Automatic citation formatting
6. **Export Options**: PDF, Markdown, JSON output formats

## Related Examples

- **Code Review Agent**: Automated code analysis
- **Data Analysis Agent**: CSV/JSON data processing
- **DevOps Agent**: Infrastructure monitoring
- **Trading Bot**: Market data analysis

## License

Part of the Adentic Framework Examples
