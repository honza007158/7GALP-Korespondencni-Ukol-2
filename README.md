# KU2 – GALPR: Cubic Bézier Spline

Java Swing application implementing **Korespondenční úkol 2 (KU2)** for GALPR: a smooth cubic Bézier spline (emulating the MS Word curve tool) together with all three optional extended tasks.

## Implemented Features

### Basic Assignment (*Základní zadání*)
- **Interactive interpolation points ($n \ge 3$):** Click on the canvas in `Spline (Basic)` mode to place interpolation points $P_1, \dots, P_n$.
- **$C^1$-continuous cubic Bézier spline (`CubicSpline`):** Extends endpoints ($P_0 = P_1$, $P_{n+1} = P_n$), computes handles $L_i, R_i = P_i \mp \frac{P_{i+1} - P_{i-1}}{6}$, and builds cubic Bézier segments $(P_i, R_i, L_{i+1}, P_{i+1})$.
- **Optimized evaluation (`BezierCurve`):** Precomputes monomial polynomial coefficients and evaluates points via Horner's method.
- **Discretization & custom rasterization (`LineDrawing`, `V_RAM`):** Samples the spline with configurable step $d$ and draws the polyline using a custom Bresenham line algorithm on `V_RAM`.

### Optional Extended Assignment (*Rozšířené zadání*)
Switch between modes using the top-left dropdown in `MainWindow`:
1. **Letter S (`LetterSOutline`, `ScanlineFill`):** 16-segment closed cubic Bézier outline of a serif letter `S` with toggleable even-odd scanline polygon fill on `V_RAM`.
2. **Morph C -> S (`BezierMorpher`):** Animated linear interpolation of control points between two-segment cubic Bézier shapes (`C` to `S`), with `Play`/`Pause` and `Reset` controls.
3. **Degree-4 Circle Approximation (`GeneralBezierCurve`, `CircleApproximation`):** Evaluates arbitrary-degree Bézier curves via De Casteljau's algorithm and optimizes $(\xi, \upsilon)$ for $P_0 = P_4 = (0, -1), P_1 = (-\xi, -1), P_2 = (0, \upsilon), P_3 = (\xi, -1)$ to approximate $x^2 + y^2 = 1$, displaying $(\xi, \upsilon)$ and radial error metrics.

## Build & Run

Requires **JDK 25** and **Maven**.

```powershell
# Compile main and test sources
mvn test-compile

# Run unit tests
java -cp "target/test-classes;target/classes" cz.osu.CubicSplineTest

# Run the GUI application
java -cp "target/classes" cz.osu.Main
```
