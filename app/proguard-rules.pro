# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in the SDK tools.

# Keep Hilt annotations
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }