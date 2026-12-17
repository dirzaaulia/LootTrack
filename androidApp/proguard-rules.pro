# Ktor and kotlinx.serialization ship their consumer rules with their artifacts.
# Koin uses the explicit DSL; no reflection or blanket package keeps are needed.
# Add only application-specific reflective entry points here when introduced.
# Preserve source locations for retracing production crashes.
-keepattributes SourceFile,LineNumberTable
