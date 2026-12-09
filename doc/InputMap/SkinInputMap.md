## Summary

Introduce the `SkinInputMap` class and the optional `BehaviorBase` utility class to simplify development of skins
for existing and custom controls.


## Problem

Developers of custom skins have to invent their own mechanisms to register and unregister handlers,
use their own implementation of platform detectors (like `isWindows()`).  There is also no convenient public API
for adding key event handlers / key bindings.

While the `Skin` is a public API, there is no convenient mechanism for registering the skin's event handlers.
Even worse, changing the skin after an application has added its own event handlers changes the invocation order
of handlers, leading to [3].



## Solution

The first step in solving the problem was the introduction of the `InputMap` incubator in JavaFX 24 [0].
The next step is to provide a similar public API for skins, in the form of the `SkinInputMap`.

The purpose of the `SkinInputMap` class is to provide convenient APIs for skins to register event handlers
and key bindings which will be registered with the `Control`'s `InputMap` at the time of `Skin.install()`
(eventually).
The `SkinInputMap` also guarantees that these handlers and key bindings will be invoked at lower priority
than the application handlers and bindings, regardless of the order of skin initialization.

As an added bonus, the optional `BehaviorBase` provides convenience methods that simplify implementation of
custom (and standard) skins.

For the complete picture that includes migration of a representative subset of simple and complex `Control`s,
please refer to the InputMap proposal [1] and draft pull request [2].


## Specification

### SkinInputMap

This class provides a secondary repository for the event handlers and key mappings created by the skin.
The handlers and key mappings will be registered against the `Control` instance during `Skin.install()`.

Most skins create stateful behavior implementations, see the
[Control Class Hierarchy](https://github.com/andy-goryachev-oracle/Test/blob/main/doc/Controls/ControlsClassHierarchy.md) .  
The most frequently used skin input map is therefore `SkinInputMap.Stateful`,
which can be obtained by calling `SkinInputMap.create()`.

For skins with stateless behaviors, a single instance of `SkinInputMap.Stateless` can be used, obtained via `SkinInputMap.createStateless()`.

The base SkinInputMap class provides the following public methods:

- public static SkinInputMap.Stateful **create**()
- public static <C extends Control> SkinInputMap.Stateless<C> **createStateless**()
- public void **addHandler**(EventCriteria, EventHandler)
- public void **addHandler**(EventType, EventHandler)
- public void **duplicateMapping**(KeyBinding, KeyBinding)
- public Set<KeyBinding> **getKeyBindings**()
- public Set<KeyBinding> **getKeyBindingsFor**(FunctionTag)
- public void **registerKey**(KeyBinding, FunctionTag)
- public void **registerKey**(KeyCode, FunctionTag)

A Stateful variant adds the following methods:

- public void **register**(FunctionTag, KeyBinding, Runnable)
- public void **register**(FunctionTag, KeyCode, Runnable)
- public void **registerFunction**(FunctionTag, BooleanSupplier)
- public void **registerFunction**(FunctionTag, Runnable)

A Stateless variant adds the following methods, which use interfaces FHandler<C> and FHandlerConditional<C>
intended to pass the reference to the source Control to the handling code:

- public void **register**(FunctionTag, KeyBinding, FHandler<C>)
- public void **register**(FunctionTag, KeyCode, FHandler<C>)
- public void **registerFunction**(FunctionTag, FHandler<C>)
- public void **registerFunction**(FunctionTag, FHandlerConditional<C>)



### BehaviorBase

This convenience class is intended to simplify creation of stateful behaviors, by maintaining an instance of `SkinInputMap` and adding helpful methods for registering key mappings and event handlers.  It enables easy integration of the default functionality into its owning `Skin` and its `getSkinInputMap()` method:

```java
    @Override
    public SkinInputMap getSkinInputMap() {
        return behavior.getSkinInputMap();
    }
```

`BehaviorBase` provides the following public methods:

- public final SkinInputMap.Stateful **getSkinInputMap**()
- public final void **traverseDown**()
- public final void **traverseLeft**()
- public final void **traverseNext**()
- public final void **traversePrevious**()
- public final void **traverseRight**()
- public final void **traverseUp**()

Initialization of the skin input map happens inside the following abstract method:

- protected abstract void **populateSkinInputMap**()

Inside that method, a number of protected methods can be used to build the skin input map:

- protected final void **addHandler**(EventCriteria, EventHandler)
- protected final void **addHandler**(EventType, EventHandler)
- protected final void **duplicateMapping**(KeyBinding, KeyBinding)
- protected final C **getControl**()
- protected final boolean **isLinux**()
- protected final boolean **isMac**()
- protected final boolean **isWindows**()
- protected final void **register**(FunctionTag, KeyBinding, BooleanSupplier)
- protected final void **register**(FunctionTag, KeyBinding, Runnable)
- protected final void **register**(FunctionTag, KeyCode, Runnable)
- protected final void **registerFunction**(FunctionTag, BooleanSupplier)
- protected final void **registerFunction**(FunctionTag, Runnable)
- protected final void **registerKey**(KeyBinding, FunctionTag)
- protected final void **registerKey**(KeyCode, FunctionTag)

[5] provides an example of the `BehaviorBase` conversion.


#### Stateless (Static) Behaviors

A number of Controls have behavior classes that require no state: examples are `DateCell`, `TabPane`, and a few more [2].
For these situations, a single static `SkinInputMap` instance might be sufficient, eliminating the need for per-instance behavior objects.

This example illustrates the use of a static behavior in the context of `TabPaneSkin`:

```java
    @Override
    public SkinInputMap getSkinInputMap() {
        // stateless input map
        return TabPaneBehavior.INPUT_MAP;
    }
```

The stateless behavior is implemented in the `TabPaneBehavior` in [4]
(provided here for illustration purposes only, as it is not part of the public API):

```java
    public class TabPaneBehavior {
         public static final SkinInputMap.Stateless<TabPane> INPUT_MAP = createInputMap();
    
        private static SkinInputMap.Stateless<TabPane> createInputMap() {
            SkinInputMap.Stateless<TabPane> m = SkinInputMap.createStateless();
            // register functions
            m.registerFunction(...);
            // register key bindings
            m.registerKey(...);
            // add mouse handler
            m.addHandler(...);
            return m;
        }
```

### Custom Skin Checklist

1. Add `public InputMap getInputMap()` method to the `Control`.
2. Create custom skin that manages the control surfaces for the `Control`.
3. Create behavior for your custom skin which attaches necessary event handlers to the skin's control surfaces.
   Extend `BehaviorBase` class to reduce the boilerplate.
4. Populate skin input map in the behavior for all the handlers and key mappings that will get attached to the `Control`.
5. Implement a `public SkinInputMap getSkinInputMap()` method in the custom skin which delegates to the behavior's
   `getSkinInputMap()`.

The steps 1 and 5 are only needed during the incubation period, since the methods mentioned there are being
discovered by reflection.


#### Example

```java
/// Custom control: a focusable label which reacts to mouse press and the 'A' key press.
public class CustomControl extends Label {
    public static final FunctionTag CLICK_A = new FunctionTag();
    private final InputMap inputMap = new InputMap(this);

    public CustomControl() {
        super("press 'A' and mouse click");
        setFocusTraversable(true);
    }

    public final InputMap getInputMap() {
        return inputMap;
    }

    @Override
    protected Skin<?> createDefaultSkin() {
        return new CustomSkin(this);
    }
}

/// Custom skin: gets its skin input map from its behavior.
public class CustomSkin extends LabelSkin {
    private final CustomBehavior behavior;

    public CustomSkin(CustomControl c) {
        super(c);
        behavior = new CustomBehavior(c);
    }

    public SkinInputMap getSkinInputMap() {
        return behavior.getSkinInputMap();
    }
}

/// Defines the internal state, the skin input map, and implements the custom behavior.
public class CustomBehavior extends BehaviorBase<CustomControl> {

    // internal state
    private boolean pressed;

    public CustomBehavior(CustomControl c) {
        super(c);
    }

    @Override
    protected void populateSkinInputMap() {
        addHandler(MouseEvent.MOUSE_PRESSED, this::onMousePressed);
        addHandler(MouseEvent.MOUSE_RELEASED, this::onMouseReleased);
        register(CustomControl.CLICK_A, KeyBinding.of(KeyCode.A), this::clickA);
    }

    private void onMousePressed(MouseEvent ev) {
        // updates the internal state
        pressed = true;
    }

    private void onMouseReleased(MouseEvent ev) {
        // updates the internal state
        pressed = false;
    }

    private void clickA() {
        // invokes the action which depends on the platform and the internal state
        if (isMac()) {
            IO.println("mac: clickA pressed=" + pressed);
        } else {
            IO.println("non-mac: clickA pressed=" + pressed);
        }
    }
}

```

### Alternatives

The functionality of `BehaviorBase` can be rolled into `SkinInputMap`, so any skin (custom and standard alike)
can simply implement the required behavior (state and methods) as part of its `SkinInputMap`.


### Future API Changes

The next, and final, step is to make the `InputMap` a property of the `Control`, and add a public `Skin.getSkinInputMap()`
method [0].


## Other API Changes

- `InputMap.removeKeyBindingsFor(FunctionTag)` method is removed.



## References

- [0] [Public InputMap (Incubator)](https://bugs.openjdk.org/browse/JDK-8343646)
- [1] https://github.com/andy-goryachev-oracle/Test/blob/main/doc/InputMap/InputMapV3.md
- [2] [8314968: Public InputMap](https://github.com/openjdk/jfx/pull/1495)
- [3] [JDK-8231245](https://bugs.openjdk.org/browse/JDK-8231245) Controls' behavior must not depend on sequence of handler registration
- [4] Example: [TabPaneBehavior](https://github.com/openjdk/jfx/pull/1495/changes#diff-a762dfb2301557eedd51694cb5b90d1060086ee1c192ec235dc7820c5907f5a3R41)
- [5] Example: [TextInputControlBehavior](https://github.com/openjdk/jfx/pull/1495/changes#diff-8a97ba966d9ece7a16dd12bd722505f1fcddc93d44a3c15f7e97777c508c0563R98)
