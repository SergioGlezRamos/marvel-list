# ML Kit creates its components by reflection, and R8 removes their constructors
-keep class * implements com.google.firebase.components.ComponentRegistrar { <init>(); }
