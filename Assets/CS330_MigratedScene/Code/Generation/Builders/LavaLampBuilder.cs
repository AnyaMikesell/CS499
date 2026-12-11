/*
 * FILE: LavaLampBuilder.cs
 * ---------------------------
 * This file contains the implementation of the LavaLampBuilder class, which is responsible
 * for building the lava lamp for the scene.
 * 
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS 499 - Computer Science Capstone
 *
 * INITIAL VERSION: November 13, 2026
 * LAST REVISED: November 23, 2026
 * 
 * RESPONSIBILITIES:
 * - Constructs the lava lamp object using a combination of primitive shapes and custom meshes.
 * - Applies appropriate transformations, materials, and lighting effects to the lava lamp object.
 * - Initiates the procedural generation process to create and position WaxSpheres within the lava lamp.
 * - Initiates the lava lamp wax sphere simulation.
 */

using UnityEngine;

namespace CS330_MigratedScene.Code.Generation.Builders
{
    using CS330_MigratedScene.Code.Core.Helpers;
    using CS330_MigratedScene.Code.Graphics;
    using CS330_MigratedScene.Code.Generation;
    using CS330_MigratedScene.Code.Simulations;
    using CS330_MigratedScene.Code.Core;
    using CS330_MigratedScene.Code.Core.Configurations;

    public class LavaLampBuilder
    {
        /// <summary>
        /// Constructs the lava lamp object using a combination of primitive shapes and custom meshes.
        /// </summary>
        /// <param name="assetManager"></param>
        /// <returns>LavaLamp as a GameObject</returns>
        public GameObject BuildLavaLamp(AssetManager assetManager)
        {
            // Create root lavaLamp object
            GameObject lavaLamp = new GameObject("LavaLamp");

            // Get Material object needed for LavaLamp components
            Material metalGalaxy = assetManager.GetMaterial("M_GalaxyMetal");
            Material lavaLampGlass = assetManager.GetMaterial("M_LavaLampGlass");
            Material wax = assetManager.GetMaterial("M_Wax");

            // Get the custom mesh needed for the LavaLamp components
            Mesh taperedCylinderMesh = assetManager.GetMesh("TaperedCylinder");

            // Reusable variables to position and scale components
            float bottomBaseHeight = 2.5f;
            float baseRadius = 3.5f;
            float bottomBasePositionY = (bottomBaseHeight / 2f);
            float origin = 0.0f;

            // TaperedCylinder mesh is not perfectly scaled, this offset helps ensure everything fits correctly due to this
            float offset = 0.01f;

            // Inverted tapered cylinder for base of lamp
            float topBasePositionY = bottomBasePositionY + bottomBaseHeight - offset;

            float glassCylinderHeight = 6.5f;
            float glassCylinderPositionY = topBasePositionY + (bottomBaseHeight / 2f) + (glassCylinderHeight / 2f);

            float topCapHeight = 1.75f;
            float topCapRadius = 2.0f;
            // Sits slightly over top of glass cylinder, so its position is lowered slightly
            float topCapPositionY = glassCylinderPositionY + (glassCylinderHeight / 2f) + (topCapHeight / 4f);

            Color lampLightColor = Color.deepPink;                               // Light color
            float lampLightIntensity = LightingConfiguration.LampPointIntensity; // Intensity of light (strength and brightness)
            float lampLightRange = LightingConfiguration.MidPointRange;          // Range of light; how far light spreads

            float onePointOneScale = 1.1f;

            // Rotation for bottom piece of base
            Quaternion verticalFlipRotation = Quaternion.Euler(180.0f, 0.0f, 0.0f);

            /* 
             * Build bottom part of base using tapered cylinder
             */

            // Build reusable tapered cylinder object for lamp base and top
            GameObject lampBase = MeshBuilder.BuildCustomMesh(taperedCylinderMesh, metalGalaxy);
            lampBase.name = "LampBase";

            // Set scale of base. These values provide a good visual baseline
            Vector3 lampBasePosition = new Vector3(origin, bottomBasePositionY, origin);
            Vector3 lampBaseScale = new Vector3(baseRadius, bottomBaseHeight, baseRadius);

            // Set position, set the scale (no rotation needed), and set as child of lavaLamp
            TransformHelper.SetTransforms(lampBase, lampBasePosition, lampBaseScale, Quaternion.identity, lavaLamp.transform);

            /* 
             * Build top of base using inverted tapered cylinder 
             */

            // Clone the shape used for the lampBase rather than calling BuildCustomMesh() again
            GameObject lampBaseTop = UnityEngine.Object.Instantiate(lampBase);
            lampBaseTop.name = "LampBaseTop";

            // Set the position of the child object as inverted on top of first base piece
            Vector3 lampBaseTopPosition = new Vector3(origin, topBasePositionY, origin);

            // Set position as the origin, set the scale, rotation (flipped upside down), and set as child of root lavaLamp object
            TransformHelper.SetTransforms(lampBaseTop, lampBaseTopPosition, lampBaseScale, verticalFlipRotation, lavaLamp.transform);

            /* 
             * Build glass container using tapered cylinder 
             */

            GameObject glassCylinder = MeshBuilder.BuildCustomMesh(taperedCylinderMesh, lavaLampGlass);
            glassCylinder.name = "GlassCylinder";

            // Position on top of upper part of base; values chosen based on visual output
            // Values chosen based on visual outputs
            Vector3 glassCylinderPosition = new Vector3(origin, glassCylinderPositionY, origin);

            // Define the scale and position for the glass portion of the lava lamp
            Vector3 glassCylinderScale = new Vector3(baseRadius, glassCylinderHeight, baseRadius);

            // Set position as the origin, set the scale, and set as child of root lavaLamp object
            TransformHelper.SetTransforms(glassCylinder, glassCylinderPosition, glassCylinderScale, Quaternion.identity, lavaLamp.transform);

            // Create and attach light object
            Light lavaLampLight = LightingManager.CreatePointLight("LavaLampLight", lampLightColor, lampLightIntensity, lampLightRange, LightShadows.None);

            glassCylinder.AddComponent<UnityEngine.Rendering.Universal.UniversalAdditionalLightData>();

            // Attach to glass
            lavaLampLight.transform.SetParent(glassCylinder.transform, true);

            // Set position (not using custom TransformHelper because it is designed for objects not lights)
            // Centered in glass
            lavaLampLight.transform.localPosition = Vector3.zero;

            /* 
             * Build wax blobs using spheres
             */

            // First, set data for LavaLampData so other classes can access glassCylinder data
            LavaLampData lavaLampData = new LavaLampData(glassCylinder, glassCylinderPosition, taperedCylinderMesh);

            GameObject waxSphereRoot = new GameObject("WaxSphereRoot");
            waxSphereRoot.transform.SetParent(lavaLamp.transform);

            // Call method to procedurally generate and place a random number of spheres in random positions of random sizes
            WaxSphereGenerator sphereGenerator = new WaxSphereGenerator();

            sphereGenerator.GenerateWaxSpheres(lavaLampData, waxSphereRoot.transform, wax);

            /* 
             * Build top cap of lava lamp using same tapered cylinder with metal galaxy material
             */

            // Clone the shape used for the lampBase
            GameObject lampCap = UnityEngine.Object.Instantiate(lampBase);
            lampCap.name = "LampCap";

            // Set the position of cap on top of glass portion
            Vector3 lampCapPosition = new Vector3(origin, topCapPositionY, origin);

            // Set the scale; cap is smaller than base pieces as it needs to roughly match tapered top of glass portion
            Vector3 lampCapScale = new Vector3(topCapRadius, topCapHeight, topCapRadius);

            // Set position as the origin, set the scale, rotation, and set as child of root lavaLamp object
            TransformHelper.SetTransforms(lampCap, lampCapPosition, lampCapScale, Quaternion.identity, lavaLamp.transform);

            // Scale lava lamp as a whole to better match original scene
            lavaLamp.transform.localScale = new Vector3(onePointOneScale, onePointOneScale, onePointOneScale);

            /*
             * Begin lava lamp wax sphere simulation
             */

            // Create simulation instance to enable dynamic wax sphere movement
            WaxSphereSimulation waxSphereSimulation = waxSphereRoot.AddComponent<WaxSphereSimulation>();

            // Start wax sphere simulation
            waxSphereSimulation.Initialize(lavaLampData);

            return lavaLamp;
        }
    }
}