# Multi-Source Candidate Data Transformer

A configurable data transformation pipeline that ingests candidate information from multiple sources such as CSV files, resumes, and GitHub profiles, normalizes and merges the data into a canonical profile, and projects it into customizable output schemas.

Built as part of the **Eightfold AI Engineering Intern Assignment**.

---

## Features

- Multi-source candidate ingestion
  - CSV
  - Resume (PDF/DOCX)
  - GitHub Profile
  - LinkedIn (stubbed/manual input)

- Configurable pipeline:

```text
Detect → Extract → Normalize → Merge → Confidence → Project → Validate
```

- Canonical candidate schema
- Source reliability-based conflict resolution
- Confidence scoring
- Config-driven output projection
- Runtime validation
- Provenance tracking for every field
- Graceful handling of incomplete or invalid sources

---

# Tech Stack

## Backend
- Java 21
- Spring Boot 3
- Maven
- Apache PDFBox
- Jackson

## Frontend
- React
- Vite
- Axios

---

# Project Structure

```text
eight-fold-assignment
│
├── data-transformer/
│   └── Spring Boot application
│
├── data-transformer-ui/
│   └── React application
|
├── design_onepager.docx
├── Eight Fold Assignment.mp4
└── README.md
```

---

# Architecture

```text
Inputs
(CSV, Resume, GitHub, LinkedIn)
            │
            ▼
        Detect Stage
            │
            ▼
        Extractors
            │
            ▼
       SourceRecords
            │
            ▼
         Normalize
            │
            ▼
            Merge
            │
            ▼
       CanonicalProfile
            │
            ▼
     Project + Validate
            │
            ▼
        Output JSON
```

---

# Canonical Schema

```text
candidate_id
full_name
emails[]
phones[]
location
headline
skills[]
experience[]
education[]
provenance[]
overall_confidence
```

---

# Normalization

| Field | Format |
|-------|---------|
| Dates | YYYY-MM |
| Phones | E.164 |
| Country | ISO-3166 Alpha-2 |
| Skills | Canonical Skill Names |

---

# Conflict Resolution Strategy

## Scalar Fields

For fields like:

- full name
- headline
- location

The highest reliability non-empty source wins.

Priority:

```text
CSV / ATS
    >
GitHub / LinkedIn
    >
Resume
```

## Collection Fields

For:

- emails
- phones
- skills
- links

Values are:

- unioned
- deduplicated

---

# Confidence Score

Overall confidence is computed using:

- field completeness
- number of corroborating sources
- source reliability

Profiles built from multiple sources receive a confidence bonus.

---

# Prerequisites

- Java 21+
- Maven 3.9+
- Node.js 20+
- npm 10+

---

# Running the Project

## 1. Clone Repository

```bash
git clone https://github.com/KartikKumar-01/eight-fold-assignment.git
cd eight-fold-assignment
```

---

# Backend Setup

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

Application starts on:

```text
http://localhost:8080
```

---

# Frontend Setup

```bash
cd frontend
npm install
npm run dev
```

Application starts on:

```text
http://localhost:5173
```

---

# API

## Transform Candidate Data

### Endpoint

```http
POST /api/v1/transform
```

### Content Type

```text
multipart/form-data
```

---

## Request Parameters

| Parameter | Type | Required |
|-----------|------|-----------|
| csv | File | No |
| resume | File | No |
| github_url | String | No |
| linkedin_url | String | No |
| config | JSON String | No |

---

# Example Request

```bash
curl -X POST http://localhost:8080/api/v1/transform \
  -F "csv=@samples/sample.csv" \
  -F "resume=@samples/sample_resume.pdf" \
  -F "github_url=https://github.com/octocat"
```

---

# Example Custom Config

```json
{
  "fields": [
    {
      "path": "full_name",
      "from": "fullName",
      "type": "string",
      "required": true
    },
    {
      "path": "primary_email",
      "from": "emails[0]",
      "type": "string"
    },
    {
      "path": "skills",
      "from": "skills[].name",
      "type": "string[]"
    }
  ],
  "include_confidence": true,
  "on_missing": "null"
}
```

---

# Sample Output

```json
{
  "full_name": "Kartik Kumar",
  "primary_email": "kartik@example.com",
  "skills": [
    "Java",
    "Spring Boot",
    "React"
  ],
  "overall_confidence": 0.91
}
```

---

# Edge Cases Handled

- Corrupt or unsupported resume files
- Missing GitHub email
- Conflicting data across sources
- Invalid phone numbers or dates
- Config references to non-existent paths
- Empty or partially available sources

---

# Design Decisions

- Config-driven output projection.
- Canonical internal schema decoupled from output schema.
- Source reliability-based conflict resolution.
- Provenance tracking for explainability.

---

# Deliberate Scope Cuts

To keep the implementation manageable within the assignment timeline:

- LinkedIn extraction is stubbed.
- Resume parsing uses heuristics instead of NLP/NER.
- Recursive multi-level array paths are not supported.

---

# Demo

The repository includes:

- `design_onepager.docx`
- `demo.mp4`
- sample inputs
- runnable source code

---

# Author

**Kartik Kumar**

B.Tech Computer Science Engineering  
GitHub: https://github.com/KartikKumar-01
