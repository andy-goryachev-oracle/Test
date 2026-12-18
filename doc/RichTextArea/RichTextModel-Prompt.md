# RichTextModel - Prompt

## Summary

Adds the `ObjectProperty<Node> promptProperty` to `RichTextArea` which enables showing a simple text prompt
or complex graphic when the model is `null` or empty.

When the prompt is shown, it communicates its textual representation via its `AccessibleAttribute.TEXT` attribute.



## Problem

This feedback for the `RichTextArea` incubator came from an external developer: ability to set prompt text
similarly to `TextArea.setPromptText()`.

Going a bit further (in the spirit of "rich text"), it should be possible to set not only a simple text,
but also complex graphic, such as icon + text, or even an interactive controls such as buttons.



## Solution

The solution is to add a `ObjectProperty<Node> promptProperty` which supplies the `Node` to be shown
when the control is empty.

The control is considered empty when:

- the model is `null`
- the model contains zero paragraphs
- the model contains exactly one paragraph with no text or embedded `Node`s.

Additionally, the `setPromptText(String)` convenience method is provided to simplify setting the text-only prompt.


### Example

```java
        setPrompt(new Button("click me"));
        setPromptText("empty");

        setPrompt(null);
        setPromptText(null);
```


## Specification

```java
    /**
     * The prompt node to display in the {@code RichTextArea}.  The prompt becomes visible when the model is
     * either {@code null} or contains no paragraphs, or contains a single paragraph with no text
     * and no embedded {@code Node}s.
     *
     * @defaultValue {@code null}
     * @return the property
     * @since 28
     */
    public final ObjectProperty<Node> promptProperty() {

    public final Node getPrompt() {

    public final void setPrompt(Node n) {
    
    /**
     * This convenience method sets the {@link #promptProperty} to a {@link Label} initialized with
     * the given text.
     * Setting {@code null} text is equivalent to setting the property value to {@code null}.
     *
     * @param text the prompt text
     * @since 28
     */
    public final void setPromptText(String text)
```

cssref.html
```css
+++ b/modules/javafx.graphics/src/main/docs/javafx/scene/doc-files/cssref.html
@@ -6790,6 +6790,7 @@
             <ul>
               <li>content &mdash; Pane</li>
               <ul>
+                <li>prompt &mdash; BorderPane</li>
```

## Other Changes

### AccessibleAttribute.TEXT

The value returned by the `queryAccessibleAttribute(AccessibleAttribute.TEXT)` with no prompt and no text in the document
is changed from `"\n"` to `null`.


### RichParagraph

Clarified null policy in `RichParagraph.of(Supplier)` method.

```java
     /**
      * Creates a paragraph consisting of a single Rectangle.
      * The paragraph will typically assume its Rectangle preferred size, or,
      * when the text wrap mode is on, might get resized to fit the available width.
      * <p>
      * The supplied generator must not cache or keep reference to the created Node,
      * but the created Node can keep a reference to the model or a property therein.
      * <p>
      * For example, a bidirectional binding between an inline control and some property in the model
      * would synchronize the model with all the views that use it.
      *
-     * @param paragraphGenerator the content generator
+     * @param paragraphGenerator the content generator, cannot be null
      * @return the RichParagraph instance
      * @throws NullPointerException if the paragraphGenerator is null
      */
     public static RichParagraph of(Supplier<Region> paragraphGenerator)
```
