# CodeArea - Folding

## Summary

Adds code folding support to the incubating `CodeArea` control.



## Problem

Code folding is a highly requested and popular feature for code editors.

The current incubating version of `CodeArea` does not support folding.  Adding such a feature using public APIs
would be extremely difficult as it requires changes to many internal classes (somewhat by design,
as this feature was originally intended as a follow-up).



## Solution

Code folding is enabled via the following new APIs:

- the `CodeArea.foldingEnabled` styleable property, mapped to the `-fx-folding-enabled` CSS property, enables the folding UI
- the `List<FoldRange> getFoldRanges(int start, int end)` method in `CodeTextModel` retrieves the folding ranges

The `FoldRange` class represents a range of two or more paragraphs that can be collapsed.  It contains the following
information:

- start paragraph index
- end paragraph index
- a string decoration to be displayed to indicate the collapsed paragraph

The `FoldRange` instances returned by `CodeArea.getFoldRanges()` are intended to be short-lived.
They become stale when a paragraph is added or removed within or before the range.
The view (`CodeAreaSkin`) tracks edits and requests updated fold ranges when necessary.


### Behavior

- nested ranges are allowed
- an edit within the collapsed range immediately expands that range
- a selection that intersects the range is cleared, and the caret moves immediately after the range, unless the selection is confined to the first paragraph
- fold ranges are requested and processed only within the sliding window
- for performance reasons, the implementation assumes that relatively few ranges will be collapsed at once


## Specification

**CodeArea**

```java
     /**
+     * Determines whether the code folding UI is enabled.
+     * Disabling previously enabled folding results in removing the UI and clearing any collapsed ranges.
+     *
+     * @return the property that controls whether the code folding UI is enabled
+     * @defaultValue false
+     * @since 29
+     */
+    public final BooleanProperty foldingEnabledProperty() {
+
+    public final boolean isFoldingEnabled() {
+
+    public final void setFoldingEnabled(boolean on) {
```

**CodeTextModel**

```java
+    /**
+     * Returns the list of fold ranges starting within the specified range.
+     * Nested ranges are allowed, but must have distinct {@code start} indexes.
+     * A {@code null} return value indicates that the model does not support folding.
+     * The ranges should be considered transient - they stop being valid once a paragraph is added or removed.
+     * The order of ranges in the list is not important.
+     * This method may return null when folding ranges are not available or code folding is not supported.
+     *
+     * @param start the start paragraph index
+     * @param end the end paragraph index
+     * @return the list of ranges, or null
+     * @since 29
+     */
+    public List<FoldRange> getFoldRanges(int start, int end) {
```

**FoldRange**

```java
/**
+ * Describes the range of paragraphs in the model which can be collapsed (folded) in the view.
+ *
+ * @param start the start paragraph index
+ * @param end the end paragraph index, inclusive
+ * @param symbol the symbol to be displayed when the range is collapsed (can be null)
+ * @since 29
+ */
+public record FoldRange(int start, int end, String symbol) {
+
+    /**
+     * Constructs the fold range with the default symbol {@code }.
+     *
+     * @param start the start paragraph index
+     * @param end the end paragraph index, inclusive
+     */
+    public static FoldRange of(int start, int end) {
+        return new FoldRange(start, end, Params.FOLD_SYMBOL);
+    }
+
+    /**
+     * Returns true if the specified paragraph index is within this range.
+     * @param index the paragraph index
+     * @return true if the index is within this range
+     */
+    public final boolean contains(int index) {
+
+    /**
+     * Determines whether the two ranges intersect.
+     * @param minIndex the smallest index
+     * @param maxIndex the largest index
+     * @return true if the two ranges intersect
+     */
+    public boolean intersects(int minIndex, int maxIndex) {
```

