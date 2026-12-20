# Procyon 0.6.0

Official stable release: <https://github.com/mstrobel/procyon/releases/tag/v0.6.0>.
The self-contained release JAR is `../lib/procyon-decompiler-0.6.0.jar`.
It bundles its dependencies; no additional Maven JARs are required. The exact
download URL and SHA-256 are recorded in `provenance.json`.

From the project directory, decompile a cleaned and verified input:

```powershell
tools/procyon/decompile.ps1 -InputPath analysis/java/procyon-input-verified.jar -OutputDirectory analysis/java/procyon-source
```

Equivalent Java command:

```powershell
java -Xmx4G -Dfile.encoding=UTF-8 -jar tools/lib/procyon-decompiler-0.6.0.jar --unicode --retain-explicit-casts -o analysis/java/procyon-source analysis/java/procyon-input-verified.jar
```

This command reads class files. It does not start the mod or load its native DLL.

## Observed support and limitations

`Java25RecordProbe.java` was compiled by JDK 25 with `--release 25` to classfile
major version 69, decompiled by the unmodified Procyon release, and recompiled
successfully with JDK 25. The probe covers a record, a compact canonical
constructor, a switch expression and invokedynamic string concatenation.
It does not establish support for all Java 25 language or preview features.

The following issues were observed on this sample and are handled elsewhere in
the restoration workflow:

* Procyon removes the `public` modifier from a public top-level record. Restore
  declaration visibility from the original class access flags.
* Record headers may use canonical-constructor parameter names. Those names
  must agree with the renamed record components and backing fields.
* Stale `InnerClasses` entries cause flat renamed classes to be printed under
  original nested names. Fix class metadata before decompilation.
* The default cast-removal transform raised a `NullPointerException` for some
  unresolved operand types. `--retain-explicit-casts` avoided those tool
  exceptions in the second complete run.
* A zero tool exit status does not establish that every method was recovered.
  Inspect emitted method-error comments and compile the result.

`smoke-input/` and `smoke-output/` preserve the requested single-record check
against `analysis/resources/marker-proved.jar`. That preliminary output is for
tool assessment and field-role review. The final input should include the
completed class/member remapping and repaired metadata.

`field-overrides-native.tsv` is generated in `analysis/java/` by
`map_native_fields.py` from 334 reviewed field roles. The generator does not
edit application source or the shared member-map generator.
