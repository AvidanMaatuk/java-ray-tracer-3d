package renderer;

import geometries.Geometry;
import geometries.Plane;
import geometries.Sphere;
import geometries.Triangle;
import lighting.AmbientLight;
import lighting.DirectionalLight;
import lighting.PointLight;
import lighting.SpotLight;
import org.junit.jupiter.api.Test;
import primitives.*;
import scene.Scene;

/**
 * Showcase scenes used in the README gallery. Each test renders one image into the {@code images} folder.
 *
 * @author Avidan and Ziv
 */
public class ShowcaseTests {

    /**
     * Adds a flat square (made of two triangles) to the scene.
     *
     * @param scene    the scene to add to
     * @param a        first corner
     * @param b        second corner
     * @param c        third corner (opposite to a)
     * @param d        fourth corner
     * @param emission the emission color of the square
     * @param material the material of the square
     */
    private static void addQuad(Scene scene, Point a, Point b, Point c, Point d, Color emission, Material material) {
        scene.geometries.add(
                new Triangle(a, b, c).setEmission(emission).setMaterial(material),
                new Triangle(a, c, d).setEmission(emission).setMaterial(material));
    }

    /**
     * Three colored spotlights (red, green and blue) light a white sphere on a white floor.
     * Where the lights overlap the colors mix, and every shadow is tinted by the lights that still reach it.
     */
    @Test
    public void rgbSpotlights() {
        Scene scene = new Scene("RGB spotlights").setAmbientLight(new AmbientLight(new Color(255, 255, 255), 0.03));
        Material matte = new Material().setKd(0.6).setKs(0.2).setNShininess(30);

        scene.geometries.add(
                new Plane(new Point(0, 0, 0), new Vector(0, 1, 0))
                        .setEmission(new Color(8, 8, 8)).setMaterial(matte),
                new Sphere(new Point(0, 25, 0), 25d)
                        .setEmission(new Color(30, 30, 30))
                        .setMaterial(new Material().setKd(0.5).setKs(0.6).setNShininess(120)));

        Point target = new Point(0, 0, 0);
        Point red = new Point(-90, 160, 60);
        Point green = new Point(90, 160, 60);
        Point blue = new Point(0, 160, -100);
        scene.lights.add(new SpotLight(new Color(380, 25, 25), red, target.subtract(red)).setKl(0.0004).setKq(0.000004));
        scene.lights.add(new SpotLight(new Color(25, 380, 25), green, target.subtract(green)).setKl(0.0004).setKq(0.000004));
        scene.lights.add(new SpotLight(new Color(25, 25, 380), blue, target.subtract(blue)).setKl(0.0004).setKq(0.000004));

        new Camera(new Point(0, 150, 300), new Vector(0, -1, -2), new Vector(0, 2, -1))
                .setVPSize(200, 200).setVPDistance(400)
                .setImageWriter(new ImageWriter("showcaseRgbSpotlights", 800, 800))
                .setRayTracer(new RayTracerBasic(scene))
                .renderImage()
                .writeToImage();
    }

    /**
     * A glass sphere, a mirror sphere and a crystal pyramid standing on a glossy checkerboard floor.
     */
    @Test
    public void checkerboardGlass() {
        Scene scene = new Scene("Checkerboard and glass")
                .setBackground(new Color(15, 20, 45))
                .setAmbientLight(new AmbientLight(new Color(255, 255, 255), 0.05));

        // checkerboard floor: 24 x 24 tiles, each 20 x 20, slightly reflective
        Material floor = new Material().setKd(0.6).setKs(0.3).setNShininess(60).setKr(0.25);
        Color dark = new Color(10, 10, 15);
        Color light = new Color(110, 110, 110);
        int tiles = 24;
        double size = 20;
        double start = -tiles * size / 2;
        for (int i = 0; i < tiles; i++)
            for (int j = 0; j < tiles; j++) {
                double x = start + i * size;
                double z = start + j * size;
                addQuad(scene,
                        new Point(x, 0, z), new Point(x + size, 0, z),
                        new Point(x + size, 0, z + size), new Point(x, 0, z + size),
                        (i + j) % 2 == 0 ? dark : light, floor);
            }

        // glass sphere
        scene.geometries.add(new Sphere(new Point(-40, 22, 10), 22d)
                .setEmission(new Color(10, 30, 40))
                .setMaterial(new Material().setKd(0.1).setKs(0.9).setNShininess(300).setKt(0.85)));
        // mirror sphere
        scene.geometries.add(new Sphere(new Point(35, 25, -25), 25d)
                .setEmission(new Color(20, 20, 20))
                .setMaterial(new Material().setKd(0.1).setKs(0.9).setNShininess(500).setKr(0.85)));

        // crystal pyramid
        Point apex = new Point(25, 45, 45);
        Point p1 = new Point(5, 0, 30);
        Point p2 = new Point(45, 0, 30);
        Point p3 = new Point(45, 0, 65);
        Point p4 = new Point(5, 0, 65);
        Color crystal = new Color(120, 20, 90);
        Material crystalMat = new Material().setKd(0.3).setKs(0.8).setNShininess(200).setKt(0.5);
        scene.geometries.add(
                new Triangle(apex, p1, p2).setEmission(crystal).setMaterial(crystalMat),
                new Triangle(apex, p2, p3).setEmission(crystal).setMaterial(crystalMat),
                new Triangle(apex, p3, p4).setEmission(crystal).setMaterial(crystalMat),
                new Triangle(apex, p4, p1).setEmission(crystal).setMaterial(crystalMat));

        scene.lights.add(new DirectionalLight(new Color(140, 130, 120), new Vector(-1, -2, -1)));
        scene.lights.add(new PointLight(new Color(260, 220, 180), new Point(60, 120, 120)).setKl(0.001).setKq(0.00002));

        new Camera(new Point(0, 90, 230), new Vector(0, -1, -3), new Vector(0, 3, -1))
                .setVPSize(200, 200).setVPDistance(280)
                .setImageWriter(new ImageWriter("showcaseCheckerboardGlass", 800, 800))
                .setRayTracer(new RayTracerBasic(scene))
                .renderImage()
                .writeToImage();
    }

    /**
     * Two parallel mirrors facing each other, one in front of the camera and one behind it, with colored
     * spheres between them: the reflections repeat into the distance until the recursion limit of the
     * ray tracer is reached.
     */
    @Test
    public void infiniteMirrors() {
        Scene scene = new Scene("Infinite mirrors")
                .setBackground(new Color(5, 5, 10))
                .setAmbientLight(new AmbientLight(new Color(255, 255, 255), 0.05));

        Material mirror = new Material().setKd(0.02).setKs(0.1).setNShininess(500).setKr(0.9);
        Color mirrorColor = new Color(2, 4, 5);
        // back mirror (z = -80) and front mirror behind the camera (z = 160)
        addQuad(scene, new Point(-200, 0, -80), new Point(200, 0, -80),
                new Point(200, 160, -80), new Point(-200, 160, -80), mirrorColor, mirror);
        addQuad(scene, new Point(-200, 0, 160), new Point(-200, 160, 160),
                new Point(200, 160, 160), new Point(200, 0, 160), mirrorColor, mirror);

        // dark floor
        scene.geometries.add(new Plane(new Point(0, 0, 0), new Vector(0, 1, 0))
                .setEmission(new Color(25, 18, 14))
                .setMaterial(new Material().setKd(0.4).setKs(0.2).setNShininess(40)));

        Material shiny = new Material().setKd(0.5).setKs(0.7).setNShininess(150);
        scene.geometries.add(
                new Sphere(new Point(-35, 14, -10), 14d).setEmission(new Color(150, 25, 25)).setMaterial(shiny),
                new Sphere(new Point(0, 18, -30), 18d).setEmission(new Color(25, 120, 50)).setMaterial(shiny),
                new Sphere(new Point(30, 10, 0), 10d).setEmission(new Color(30, 45, 160)).setMaterial(shiny),
                new Sphere(new Point(10, 7, 25), 7d).setEmission(new Color(160, 130, 15)).setMaterial(shiny));

        scene.lights.add(new PointLight(new Color(300, 280, 260), new Point(0, 90, 40)).setKl(0.0005).setKq(0.00005));

        new Camera(new Point(-40, 45, 130), new Vector(0.25, -0.2, -1), new Vector(0, 1, -0.2))
                .setVPSize(200, 200).setVPDistance(220)
                .setImageWriter(new ImageWriter("showcaseInfiniteMirrors", 800, 800))
                .setRayTracer(new RayTracerBasic(scene))
                .renderImage()
                .writeToImage();
    }
}
