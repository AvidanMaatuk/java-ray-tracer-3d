# Java Ray Tracer

A 3D rendering engine written from scratch in plain Java. It turns a scene description (shapes, materials, lights and a camera) into a photorealistic image by tracing rays of light through every pixel.

![Final scene: transparent and reflective spheres, a pyramid and depth of field](docs/gallery/ourImageFinalPic.png)

## Background

We built this project in the **Introduction to Software Engineering** course (ISE, Hebrew year 5783 / 2023). The course uses ray tracing to teach software engineering practice. The project grew in stages, and each stage added a layer to the engine:

1. **Primitives:** points, vectors, rays and colors, with careful floating-point handling.
2. **Geometries:** spheres, planes and triangles, each able to compute where a ray hits it.
3. **Camera:** builds one ray from the eye through every pixel of a virtual view plane.
4. **Lighting:** ambient, directional, point and spot lights, shaded with the Phong reflection model.
5. **Shadows, reflection and refraction:** recursive ray tracing for mirrors, glass and transparent shadows.
6. **Improvements:** depth of field, axis-aligned bounding boxes (AABB) and parallel rendering.

The classes are covered by JUnit 5 tests built around equivalence partitions and boundary values. The design follows the course's rules: small value types, builder-style setters, and a clear split between the scene, the camera and the ray tracer.

## How it works

For every pixel, the camera shoots a ray into the scene and the ray tracer finds the closest object it hits. The color at that point is the sum of:

- **Emission:** the object's own color.
- **Local lighting (Phong model):** diffuse and specular light from every light source that can see the point. A shadow ray is cast toward each light. Objects in the way block the light, or tint it if they are transparent.
- **Global effects:** if the material is reflective (`kR`) or transparent (`kT`), a new ray is traced recursively from the hit point. Recursion stops after 10 levels or once a ray's contribution is too small to matter.

**Depth of field** works like a real camera lens. Instead of one ray per pixel, the camera casts many rays from random points on an aperture, all aimed at the same point on the focal plane. Objects at the focal distance stay sharp and everything else blurs.

**Performance:** geometries carry axis-aligned bounding boxes, so most rays are rejected without a full intersection test, and pixels are rendered in parallel across all CPU cores.

## Gallery

### Showcase scenes

These scenes are rendered by `unittests/renderer/ShowcaseTests.java`.

| RGB spotlights | Checkerboard and glass | Infinite mirrors |
| :---: | :---: | :---: |
| ![RGB spotlights](docs/gallery/showcaseRgbSpotlights.png) | ![Checkerboard and glass](docs/gallery/showcaseCheckerboardGlass.png) | ![Infinite mirrors](docs/gallery/showcaseInfiniteMirrors.png) |
| Red, green and blue spotlights light one white sphere. Each shadow takes the color of the two lights that still reach it. | A glass sphere bends the checkerboard behind it, a mirror sphere reflects the board, and light passes through the transparent pyramid. | Two parallel mirrors face each other and repeat the spheres into the distance until the recursion limit is reached. |

### Course milestones

| Refraction and shadow | Mirrored spheres | Sphere lit by 3 lights |
| :---: | :---: | :---: |
| ![Refraction and shadow](docs/gallery/refractionShadow.png) | ![Mirrored spheres](docs/gallery/reflectionTwoSpheresMirrored.png) | ![Sphere lit by 3 lights](docs/gallery/sphere3lights.png) |

| Sphere shadow on triangles | Triangles lit by 3 lights | 3D Star of David |
| :---: | :---: | :---: |
| ![Sphere shadow on triangles](docs/gallery/shadowTrianglesSphere.png) | ![Triangles lit by 3 lights](docs/gallery/triangles3lights.png) | ![3D Star of David](docs/gallery/starOfDavid3D.png) |

## Project structure

```
src/
├── primitives/   Point, Vector, Ray, Color, Double3, Material, Util
├── geometries/   Sphere, Plane, Triangle, Geometries (scene container), Intersectable + AABB
├── lighting/     AmbientLight, DirectionalLight, PointLight, SpotLight
├── scene/        Scene: background, ambient light, geometries and lights
└── renderer/     Camera, RayTracerBasic, ImageWriter, PixelManager
unittests/        JUnit 5 tests for every package, plus the scenes that render the images
docs/gallery/     Rendered images shown in this README
```

## Getting started

**Requirements:** JDK 19 or newer. The JUnit 5 jars are included in `lib/`.

### IntelliJ IDEA

Open the folder as a project (the `.iml` file is included) and run any test class. Rendered images are written to an `images/` folder in the project root.

### Command line

Create the output folders:

```bash
mkdir -p build images
```

Compile the engine and the tests:

```bash
javac -d build -cp "lib/*" $(find src unittests -name '*.java')
```

Download the JUnit console runner:

```bash
curl -sSLo junit-console.jar https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.8.1/junit-platform-console-standalone-1.8.1.jar
```

Run every test (this also renders the course images):

```bash
java -jar junit-console.jar -cp build --scan-classpath
```

Render only the showcase scenes:

```bash
java -jar junit-console.jar -cp build --select-class renderer.ShowcaseTests
```

## Example: building a scene

```java
Scene scene = new Scene("Demo")
        .setAmbientLight(new AmbientLight(new Color(255, 255, 255), 0.05));

scene.geometries.add(
        new Plane(new Point(0, 0, 0), new Vector(0, 1, 0))
                .setEmission(new Color(20, 20, 20))
                .setMaterial(new Material().setKd(0.6).setKs(0.2).setNShininess(30)),
        new Sphere(new Point(0, 25, 0), 25d)
                .setEmission(new Color(0, 0, 120))
                .setMaterial(new Material().setKd(0.5).setKs(0.5).setNShininess(100).setKr(0.3)));

scene.lights.add(new PointLight(new Color(500, 400, 300), new Point(60, 120, 80)).setKl(0.001));

new Camera(new Point(0, 150, 300), new Vector(0, -1, -2), new Vector(0, 2, -1))
        .setVPSize(200, 200).setVPDistance(400)
        .setDof(310, 2, 30)            // optional: depth of field
        .setImageWriter(new ImageWriter("demo", 800, 800))
        .setRayTracer(new RayTracerBasic(scene))
        .renderImage()
        .writeToImage();               // saves images/demo.png
```

## Authors

- **Avidan Maatuk**
- **Ziv Farjun**

The course staff supplied some base classes, such as `Color`, `Util`, `ImageWriter` and `PixelManager`.
