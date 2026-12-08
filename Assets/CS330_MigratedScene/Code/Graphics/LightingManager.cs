/*
 * FILE: LightingManager.cs
 * ---------------------------
 * This file contains the implementation of the LightingManager class, which is responsible
 * for creating the different types of lights needed for the scene.
 * 
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS 499 - Computer Science Capstone
 *
 * INITIAL VERSION: November 13, 2026
 * LAST REVISED: November 14, 2026
 * 
 * RESPONSIBILITIES:
 * - Create Light objects based on specified parameters.
 * - Enables creation of Directional, Point, and Spot lights.
 */

using UnityEngine;

namespace CS330_MigratedScene.Code.Graphics
{
    public class LightingManager
    {
        /// <summary>
        /// Creates a Directional light which offers uniform lighting across entire scene.
        /// </summary>
        /// <param name="lightName">Name of the light object.</param>
        /// <param name="color">Color for the light.</param>
        /// <param name="intensity">Intensity of light color.</param>
        /// <param name="shadows">Shadow type created by the light.</param>
        /// <returns>Completed directional light.</returns>
        public static Light CreateDirectionalLight(string lightName, Color color, float intensity, LightShadows shadows)
        {
            // Ensures unique names for game objects
            GameObject directionalLight = new GameObject(lightName);

            // Create Light component
            Light light = directionalLight.AddComponent<Light>();

            // Define light type and set relevant attributes
            light.type = LightType.Directional;

            light.color = color;

            light.intensity = intensity;

            light.shadows = shadows;

            return light;
        }

        /// <summary>
        /// Creates a Point light which shines in all directions.
        /// </summary>
        /// <param name="lightName">Name of the Light object.</param>
        /// <param name="color">Color for the light.</param>
        /// <param name="intensity">Intensity of the light color.</param>
        /// <param name="range">The illumination range for the light.</param>
        /// <param name="shadows">The type of shadows created by the light.</param>
        /// <returns>Light of type Point</returns>
        public static Light CreatePointLight(string lightName, Color color, float intensity, float range, LightShadows shadows)
        {
            // Ensures unique names for game objects
            GameObject pointLight = new GameObject(lightName);

            // Create Light component
            Light light = pointLight.AddComponent<Light>();

            // Define light type and set the relevant attributes
            light.type = LightType.Point;

            light.color = color;
            
            light.intensity = intensity;

            light.range = range;

            light.shadows = shadows;

            return light;
        }

        /// <summary>
        /// Creates a Spot light which emits light from a point in a cone shape.
        /// </summary>
        /// <param name="lightName">Name of the light object.</param>
        /// <param name="color">Color for the light.</param>
        /// <param name="intensity">Intensity of the light color.</param>
        /// <param name="range">Illumination range for the light.</param>
        /// <param name="shadows">Type of shadows produced by light.</param>
        /// <param name="outerConeAngle">Lighting attenuation; distance and speed at which light falls of.</param>
        /// <param name="innerConeAngle">Angle where the lighting is sharpest.</param>
        /// <returns>The created Spot Light object.</returns>
        public static Light CreateSpotLight(string lightName, Color color, float intensity, float range, LightShadows shadows, 
            float outerConeAngle, float innerConeAngle)
        {
            // Ensures unique names for game objects
            GameObject spotLight = new GameObject(lightName);

            // Create Light component
            Light light = spotLight.AddComponent<Light>();

            // Define light type and set the relevant attributes
            light.type = LightType.Spot;

            light.color = color;

            light.intensity = intensity;

            light.range = range;

            light.shadows = shadows;

            // Cone of light angle; defines how light intensity falls off (attenuation) as well as where edge of light is
            light.spotAngle = outerConeAngle;

            // Angle where light is strongest; used to control sharpness of light in inner cone
            light.innerSpotAngle = innerConeAngle;

            return light;
        }
    }
}