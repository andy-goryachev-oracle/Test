# RichTextModel - Prompt

## Summary

Adds the `prompt` property to the `RichTextArea` to support showing a simple text prompt or complex graphic
when the model is `null` or empty.

When the prompt is shown, it communicates its textual representation via the `AccessibleAttribute.TEXT` attribute,
or, in case of a `Node`, by delegating to that Node's `queryAccessibleAttribute()` method.



## Problem

This feedback for the `RichTextArea` incubator came from an external developer: ability to set prompt text
similarly to `TextArea.setPromptText()`.

Going a bit further (in the spirit of "rich text"), it should be possible to set not only a simple text,
but also complex graphic, such as icon + text, or even an interactive controls such as buttons.



## Solution

The solution is to add a `prompt` property of type `Object`, which can be either:

- a `String`
- a `Node`
- a `Supplier<? extends Node>`
- a `null`

A `String` value set results in the text being shown inside a semi-transparent Label when the prompt is shown.

A `Node` value will be shown directly.

A `null` value disables the prompt.

To add more flexibility, `setPrompt(Supplier<Object>)` method enables the lazy initialization of the prompt or the use
of lambda expression.  The value obtained by this method will be interpreted using the same rules as listed above
(including `null`).


### Example

```java
        setPrompt("empty");
        setPrompt(() -> new Button("click me"));
        setPrompt(null);
        setPrompt((String)null);
        setPrompt((Supplier)null);
```


## Specification

```java
    /**
     * The prompt to display in the {@code RichTextArea}.  The prompt becomes visible when the model is
     * either {@code null} or contains no text segments or embedded {@code Node}s.
     * <p>
     * For maximum flexibility, this property accepts an {@code Object} which can be either
     * <ul>
     *   <li>a {@code String}
     *   <li>a {@code Node}
     *   <li>a {@code Supplier<? extends Node>}
     * </ul>
     * A {@code null} value set or supplied removes the prompt.
     * <p>
     * If the property is set to a {@code Node} value, or a {@code Supplier} that supplies a {@code Node},
     * that node will be used.  A {@code String} value will be used directly, all other types will be
     * ignored and treated as equivalent to a {@code null} prompt.
     *
     * @defaultValue {@code null}
     * @return the property
     * @since 28
     */
    public final ObjectProperty<Object> promptProperty() {

    public final Object getPrompt() {

    public final void setPrompt(Object x) {
    
    /**
     * Sets the value of the property {@link #prompt}.  The provided {@code Supplier} might be
     * invoked zero or more times.  Any previously supplied {@code Node} will get discarded.
     * The skin may set the following properties of the supplied {@code Node}:
     * {@link Node#getStyleClass()}, {@link Node#visibleProperty()}, and {@link Node#managedProperty()}.
     * Supplied {@code null} value removes the prompt.
     *
     * @param sup the prompt Node supplier
     * @since 28
     */
    public final void setPrompt(Supplier<? extends Node> sup)
```

## Other Changes

### AccessibleAttribute.TEXT

The value returned by the `queryAccessibleAttribute(AccessibleAttribute.TEXT)` with no prompt and no text in the document
is changed from `"\n"` to `null`.
