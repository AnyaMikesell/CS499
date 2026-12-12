/*
 * FILE: LightSwitchBuilder.cs
 * ---------------------------
 * This file contains the implementation of the LightSwitchBuilder class, which is responsible
 * for building the light switch object.
 * 
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS 499 - Computer Science Capstone
 *
 * INITIAL VERSION: November 13, 2026
 * LAST REVISED: November 14, 2026
 * 
 * RESPONSIBILITIES:
 * - Constructs the light switch object using a combination of primitive shapes and custom meshes.
 * - Applies appropriate transformations and materials to the light switch object.
 */

using UnityEngine;

namespace CS330_MigratedScene.Code.Generation.Builders
{
    using CS330_MigratedScene.Code.Core.Helpers;
    using CS330_MigratedScene.Code.Graphics;
    public class LightSwitchBuilder
    {
        /// <summary>
        /// Constructs the light switch object using a combination of primitive shapes and custom meshes.
        /// </summary>
        /// <param name="assetManager"></param>
        /// <returns>LightSwitch as a GameObject</returns>
        public GameObject BuildLightSwitch(AssetManager assetManager)
        {
            GameObject lightSwitch = new GameObject("LightSwitch");

            Material lightSwitchMaterial = assetManager.GetMaterial("M_Plastic");

            Material togglePlateMaterial = assetManager.GetMaterial("M_GrayPlastic");

            float zero = 0.0f;
            float plateHeight = 3.7f;
            float plateWidth = 2.6f;
            float plateThickness = 0.1f;

            float platePositionZ = zero - (plateThickness / 2f);

            float togglePlateHeight = plateHeight / 4f;
            float togglePlateWidth = plateWidth / 6f;
            float togglePlateThickness = plateThickness / 2f;

            float togglePlatePositionY = zero;
            float togglePlatePositionZ = platePositionZ - (plateThickness / 2f);

            float toggleLength = togglePlateHeight / 2f;
            float toggleWidth = toggleLength / 2f;

            float togglePositionY = togglePlatePositionY;
            float togglePositionZ = togglePlatePositionZ - (togglePlatePositionZ / 2f) - (toggleLength / 2f);

            float toggleRotationDegrees = -25.0f;

            float onePointOneScale = 1.1f;

            /* 
             * Build light switch plate using cube
             */

            GameObject lightSwitchPlate = MeshBuilder.BuildPrimitiveMesh(PrimitiveType.Cube, lightSwitchMaterial);
            lightSwitchPlate.name = "LightSwitchPlate";

            Vector3 lightSwitchPlateScale = new Vector3(plateWidth, plateHeight, plateThickness);

            Vector3 lightSwitchPlatePosition = new Vector3(zero, zero, platePositionZ);

            TransformHelper.SetTransforms(lightSwitchPlate, lightSwitchPlatePosition, lightSwitchPlateScale, Quaternion.identity, lightSwitch.transform);

            /* 
             * Build light switch toggle opening
             */

            GameObject lightSwitchTogglePlate = MeshBuilder.BuildPrimitiveMesh(PrimitiveType.Cube, togglePlateMaterial);
            lightSwitchTogglePlate.name = "LightSwitchTogglePlate";

            Vector3 lightSwitchTogglePlateScale = new Vector3(togglePlateWidth, togglePlateHeight, togglePlateThickness);

            Vector3 lightSwitchTogglePlatePosition = new Vector3(zero, togglePlatePositionY, togglePlatePositionZ);

            TransformHelper.SetTransforms(lightSwitchTogglePlate, lightSwitchTogglePlatePosition, lightSwitchTogglePlateScale, Quaternion.identity, lightSwitch.transform);


            /* 
             * Build switch itself using elongated cube
             */

            GameObject lightSwitchToggle = MeshBuilder.BuildPrimitiveMesh(PrimitiveType.Cube, lightSwitchMaterial);
            lightSwitchToggle.name = "LightSwitchToggle";

            Vector3 lightSwitchToggleScale = new Vector3(toggleWidth, toggleWidth, toggleLength);

            Vector3 lightSwitchTogglePosition = new Vector3(zero, togglePositionY, togglePositionZ);

            Quaternion toggleRotation = Quaternion.Euler(toggleRotationDegrees, zero, zero);

            TransformHelper.SetTransforms(lightSwitchToggle, lightSwitchTogglePosition, lightSwitchToggleScale, toggleRotation, lightSwitch.transform);

            // Scale to better match original scene
            lightSwitch.transform.localScale = new Vector3(onePointOneScale, onePointOneScale, onePointOneScale);

            return lightSwitch;
        }
    }
}