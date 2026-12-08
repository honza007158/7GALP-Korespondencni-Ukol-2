# KU2 – GALPR: Cubic Bézier Spline

Java Swing application implementing **Korespondenční úkol 2 (KU2)** for GALPR: a smooth cubic Bézier spline emulating the MS Word curve tool.

## Implemented Features

- **Interactive interpolation points ($n \ge 3$):** Click on the canvas to place interpolation points $P_1, \dots, P_n$.
- **$C^1$-continuous cubic Bézier spline (`CubicSpline`):** Extends endpoints ($P_0 = P_1$, $P_{n+1} = P_n$), computes handles $L_i, R_i = P_i \mp \frac{P_{i+1} - P_{i-1}}{6}$, and builds cubic Bézier segments $(P_i, R_i, L_{i+1}, P_{i+1})$.
- **Optimized evaluation (`BezierCurve`):** Computes monomial polynomial coefficients and evaluates points via Horner's method.
- **Discretization & custom rasterization (`LineDrawing`, `V_RAM`):** Samples the spline with configurable step $d$ and draws the polyline using a custom Bresenham line algorithm on `V_RAM`.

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
