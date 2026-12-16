## Summary

Add a new method to the `RichTextArea` class and its sibling `CodeArea` to allow for
programmatic positioning of the caret within the viewport.



## Problem

It is impossible to scroll the view to place the caret at a specific position using existing public APIs.
This feature has been requested in [0], for example.



## Solution

The solution involves adding a new method which scrolls the view (without changing the caret position within the text).



## Specification


```java
    /**
     * Attempts to scroll the caret to the location within the viewport determined by the fraction alongside each axis,
     * within the range available using the mouse or keyboard.
     * For example, calling this method with (0, 0.5) tries to position the caret at the left side halfway down
     * vertically, subject to the scroll limit.
     * Both parameters are clamped to be within [0.0 ... 1.0] range, {@link Double#NaN} is treated as 0.0.
     * The {@code hFraction} parameter is ignored when {@link #wrapTextProperty()} is {@code true}.
     * This method is a no-op when the skin or the selection is {@code null}.
     *
     * @param horFraction the fraction of the viewport width
     * @param verFraction the fraction of the viewport height
     * @since 28
     */
    public final void scrollCaretInView(double horFraction, double verFraction)
```


## Testing

`RichTextAreaDemoApp` adds a "Scroll to" button to demonstrate the feature.



## References

- [0] [JabRef issue #17771](https://github.com/JabRef/jabref/issues/17771)


/csr
