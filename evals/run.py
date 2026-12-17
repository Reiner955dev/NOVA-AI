#!/usr/bin/env python3
"""Ejecutor de evaluación local de Orbit Engine. No modifica el motor."""
from __future__ import annotations
import base64, json, pathlib, subprocess, tempfile, time, sys
ROOT = pathlib.Path(__file__).resolve().parents[1]
ENGINE = ROOT / "android/app/src/main/java/com/orbitai/app/OrbitEngine.java"
CASES = pathlib.Path(__file__).with_name("cases.jsonl")
HARNESS = r"""
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
public class OrbitEvalHarness {
  static String dec(String s) { return new String(Base64.getDecoder().decode(s), StandardCharsets.UTF_8); }
  static String enc(String s) { return Base64.getEncoder().encodeToString(s.getBytes(StandardCharsets.UTF_8)); }
  public static void main(String[] args) throws Exception {
    BufferedReader in = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
    String line;
    while ((line = in.readLine()) != null) {
      String[] p = line.split("\\t", -1);
      try {
        String answer = com.orbitai.app.OrbitEngine.generate(dec(p[0]), dec(p[1]), dec(p[2]));
        System.out.println(enc(answer));
      } catch (Throwable ex) {
        System.out.println(enc("EVAL_RUNTIME_ERROR: " + ex.getClass().getSimpleName()));
      }
    }
  }
}
"""
def b64(s: str) -> str:
    return base64.b64encode(s.encode()).decode()
def main():
    cases = [json.loads(x) for x in CASES.read_text(encoding="utf-8").splitlines() if x.strip()]
    if not ENGINE.exists():
        raise SystemExit(f"No se encuentra el motor: {ENGINE}")
    with tempfile.TemporaryDirectory(prefix="orbit-evals-") as td:
        td = pathlib.Path(td)
        harness = td / "OrbitEvalHarness.java"
        harness.write_text(HARNESS, encoding="utf-8")
        compile_cmd = ["javac", "-encoding", "UTF-8", "-d", str(td), str(ENGINE), str(ENGINE.with_name("OrbitReasoner.java")), str(ENGINE.with_name("OrbitCognitiveEngine.java")), str(harness)]
        started = time.perf_counter()
        compiled = subprocess.run(compile_cmd, text=True, capture_output=True)
        if compiled.returncode:
            print(compiled.stderr)
            raise SystemExit("No se pudo compilar OrbitEngine; no se ejecutaron pruebas.")
        payload = "".join("\t".join([b64(c["prompt"]), b64(c.get("model","core")), b64(c.get("context",""))]) + "\n" for c in cases)
        run = subprocess.run(["java", "-cp", str(td), "OrbitEvalHarness"], input=payload, text=True, capture_output=True)
        if run.returncode:
            print(run.stderr)
            raise SystemExit("Falló el proceso de evaluación.")
        outputs = run.stdout.splitlines()
        if len(outputs) != len(cases):
            raise SystemExit(f"Salidas incompletas: {len(outputs)} de {len(cases)}")
        results = []
        for case, encoded in zip(cases, outputs):
            try:
                answer = base64.b64decode(encoded).decode("utf-8")
            except Exception:
                answer = "EVAL_OUTPUT_DECODE_ERROR"
            expected = case["expect"]
            passed = any(token.casefold() in answer.casefold() for token in expected)
            results.append({**case, "passed": passed, "answer": answer})
    elapsed = time.perf_counter() - started
    categories = {}
    for cat in sorted({r["category"] for r in results}):
        subset = [r for r in results if r["category"] == cat]
        categories[cat] = {"passed": sum(r["passed"] for r in subset), "total": len(subset),
                           "score": round(100 * sum(r["passed"] for r in subset) / len(subset), 2)}
    report = {"engine": "Orbit Engine v0.7", "tests": len(results), "elapsed_seconds": round(elapsed, 3),
              "categories": categories, "passed": sum(r["passed"] for r in results),
              "failed": sum(not r["passed"] for r in results), "results": results}
    out_json = pathlib.Path(__file__).with_name("baseline-report.json")
    out_md = pathlib.Path(__file__).with_name("baseline-report.md")
    out_json.write_text(json.dumps(report, ensure_ascii=False, indent=2), encoding="utf-8")
    lines = ["# Informe de evaluación — Orbit Engine v0.7", "", f"- Pruebas: {len(results)}",
             f"- Aprobadas: {report['passed']}", f"- Fallidas: {report['failed']}",
             f"- Tiempo total de compilación y ejecución: {elapsed:.3f} s", "", "| Categoría | Aprobadas | Total | Puntaje |",
             "|---|---:|---:|---:|"]
    for cat, data in categories.items():
        lines.append(f"| {cat} | {data['passed']} | {data['total']} | {data['score']:.2f}% |")
    lines += ["", "## Casos fallidos", ""]
    for r in results:
        if not r["passed"]:
            lines += [f"### {r['id']}", f"- Entrada: {r['prompt']}", f"- Esperado: {' / '.join(r['expect'])}",
                      f"- Respuesta: {r['answer']}", ""]
    out_md.write_text("\n".join(lines), encoding="utf-8")
    print(json.dumps({k:v for k,v in report.items() if k != "results"}, ensure_ascii=False, indent=2))
    print(f"Informe: {out_md}")
    return 0
if __name__ == "__main__":
    raise SystemExit(main())
