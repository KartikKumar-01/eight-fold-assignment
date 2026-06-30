import { useState } from "react";
import axios from "axios";
import "./App.css";

function App() {
  const [csv, setCsv] = useState(null);
  const [resume, setResume] = useState(null);
  const [githubUrl, setGithubUrl] = useState("");
  const [config, setConfig] = useState("");
  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();

    const formData = new FormData();

    if (csv) formData.append("csv", csv);
    if (resume) formData.append("resume", resume);
    if (githubUrl) formData.append("github_url", githubUrl);
    if (config.trim()) formData.append("config", config);

    try {
      setLoading(true);

      const response = await axios.post(
        "http://localhost:8080/api/v1/transform",
        formData,
        {
          headers: {
            "Content-Type": "multipart/form-data",
          },
        }
      );

      setResult(response.data);
    } catch (err) {
      console.error(err);

      setResult(
        err.response?.data || {
          error: "Something went wrong",
        }
      );
    } finally {
      setLoading(false);
    }
  };

  const downloadJson = () => {
    if (!result) return;

    const blob = new Blob(
      [JSON.stringify(result, null, 2)],
      { type: "application/json" }
    );

    const url = window.URL.createObjectURL(blob);

    const a = document.createElement("a");
    a.href = url;
    a.download = "transformed-data.json";
    a.click();

    window.URL.revokeObjectURL(url);
  };

  return (
    <div className="container">
      <h1>Candidate Data Transformer</h1>

      <form onSubmit={handleSubmit}>
        <div className="field">
          <label>CSV File</label>
          <input
            type="file"
            accept=".csv"
            onChange={(e) => setCsv(e.target.files[0])}
          />
        </div>

        <div className="field">
          <label>Resume</label>
          <input
            type="file"
            accept=".pdf,.doc,.docx"
            onChange={(e) => setResume(e.target.files[0])}
          />
        </div>

        <div className="field">
          <label>GitHub URL</label>
          <input
            type="text"
            placeholder="https://github.com/user"
            value={githubUrl}
            onChange={(e) => setGithubUrl(e.target.value)}
          />
        </div>

        <div className="field">
          <label>Custom Config JSON</label>
          <textarea
            rows="12"
            placeholder="Optional OutputConfig JSON"
            value={config}
            onChange={(e) => setConfig(e.target.value)}
          />
        </div>

        <button disabled={loading}>
          {loading ? "Transforming..." : "Transform"}
        </button>
      </form>

      {result && (
        <>
          <div className="result-header">
            <h2>Response</h2>
            <button onClick={downloadJson}>
              Download JSON
            </button>
          </div>

          <pre>{JSON.stringify(result, null, 2)}</pre>
        </>
      )}
    </div>
  );
}

export default App;