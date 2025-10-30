# Example Domains

This directory contains **example domain implementations** to demonstrate how to use the ade Agent Platform. These are **reference implementations** and **templates** for building your own domains.

## What Are These?

These examples show how to structure domain plugins for the ade Agent Platform:

- **software-engineering/** - Example domain with 13 software development agents (developer, QA, security, etc.)
- **healthcare/** - Example domain with 4 healthcare agents (diagnostics, triage, treatment, pharmacy)
- **legal/** - Example domain with 4 legal agents (contract review, compliance, litigation, IP)

## Domain Structure

Each domain follows this structure:

```
domain-name/
├── domain.yaml           # Domain metadata (name, version, enabled status)
└── agents/
    ├── agent1.yaml       # Agent configuration (role, capabilities, prompts)
    ├── agent2.yaml
    └── ...
```

## Using Examples in Your Application

### Option 1: Use Examples Directly (Development/Testing)

The platform defaults to loading from `examples/` for quick testing:

```bash
# Run with example domains
mvn spring-boot:run
```

### Option 2: Create Your Own Domains (Production)

1. **Copy an example domain** as a template:

   ```bash
   cp -r examples/software-engineering my-custom-domain
   ```
2. **Customize the domain:**
   - Edit `domain.yaml` (name, description, version)
   - Modify agents in `agents/*.yaml`
   - Add/remove agents as needed
3. **Configure your application** to use custom domains:

   ```yaml
   # application.yml
   agents:
     domains-path: /path/to/your/domains
   ```
4. **Or set via environment variable:**

   ```bash
   export AGENTS_DOMAINS_PATH=/path/to/your/domains
   mvn spring-boot:run
   ```

## Domain Plugin Format

### domain.yaml

```yaml
name: "your-domain-name"
version: "1.0.0"
description: "Description of your domain"
outputFormats:
  - technical
  - business
  - executive
agentDirectory: "agents/"
enabled: true
metadata:
  category: "your-category"
  author: "Your Name"
  license: "MIT"
```

### agents/your-agent.yaml

```yaml
name: "Agent Role Name"
description: "What this agent does"
capabilities:
  - "Capability 1"
  - "Capability 2"
  - "Capability 3"
temperature: 0.7
maxTokens: 4096
outputFormat: "technical"
promptTemplate: |
  You are an expert {role}.

  Your task: {task}

  Provide detailed, actionable responses.
```

## Key Principles

1. **Examples are templates** - Copy and customize, don't use directly in production
2. **Domains are independent** - Each domain is self-contained with its own agents
3. **YAML-driven** - No code changes needed to add/modify agents
4. **Platform-agnostic** - The ade Agent Platform is domain-independent

## Creating New Domains

To create a brand new domain from scratch:

```bash
# Create domain structure
mkdir -p my-domain/agents

# Create domain.yaml
cat > my-domain/domain.yaml <<EOF
name: "my-domain"
version: "1.0.0"
description: "My custom domain"
outputFormats:
  - technical
agentDirectory: "agents/"
enabled: true
EOF

# Create first agent
cat > my-domain/agents/my-agent.yaml <<EOF
name: "My Agent"
description: "My custom agent"
capabilities:
  - "Task 1"
  - "Task 2"
temperature: 0.7
maxTokens: 2048
outputFormat: "technical"
promptTemplate: |
  You are a {role}.
  Task: {task}
EOF
```

## Example Domain Descriptions

### software-engineering

**Purpose:** Software development lifecycle agents
**Agents:** 13 (Developer, QA, Security, DevOps, Manager, Product Owner, SRE, Data Engineer, Compliance, Executive, UI/UX Designer, Technical Writer, Customer Support)
**Use Case:** Software projects, code reviews, testing, deployment, operations

### healthcare

**Purpose:** Healthcare and medical workflow agents
**Agents:** 4 (Diagnostics, Triage, Treatment, Pharmacy)
**Use Case:** Patient care workflows, medical decision support

### legal

**Purpose:** Legal practice and compliance agents
**Agents:** 4 (Contract Review, Compliance, Litigation, Intellectual Property)
**Use Case:** Legal document review, compliance checking, case analysis

## Documentation

For more information, see:
- **Main README:** `/home/developer/software-engineer/ade-agent-platform/README.md`
- **Branding Guide:** `/home/developer/software-engineer/doc/3-design/ade-branding-alignment.md`

---

**Note:** These examples are provided for demonstration and educational purposes. Customize them to fit your specific use cases and requirements.
