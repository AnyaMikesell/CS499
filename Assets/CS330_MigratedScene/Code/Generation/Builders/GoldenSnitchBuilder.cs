/*
 * FILE: GoldenSnitchBuilder.cs
 * ---------------------------
 * This file contains the implementation of the GoldenSnitchBuilder class, which is responsible
 * for building the Golden Snitch dome object.
 * 
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS 499 - Computer Science Capstone
 *
 * INITIAL VERSION: November 13, 2026
 * LAST REVISED: November 18, 2026
 * 
 * RESPONSIBILITIES:
 * - Constructs the Golden Snitch decorative dome object using primitive shapes and custom meshes.
 * - Applies appropriate transformations and materials to each object used.
 */

using UnityEngine;

namespace CS330_MigratedScene.Code.Generation.Builders
{
    using CS330_MigratedScene.Code.Core.Helpers;
    using CS330_MigratedScene.Code.Graphics;

    public class GoldenSnitchBuilder
    {
        /// <summary>
        /// Constructs the Golden Snitch decoration object using a combination of primitive shapes and custom meshes.
        /// </summary>
        /// <param name="assetManager">AssetManager class instance; needed to access materials and custom shape meshes.</param>
        /// <returns>GoldenSnitch as a GameObject</returns>
        public GameObject BuildGoldenSnitch(AssetManager assetManager)
        {
            GameObject goldenSnitch = new GameObject("GoldenSnitch");

            Material goldMaterial = assetManager.GetMaterial("M_Gold");
            Material domeMaterial = assetManager.GetMaterial("M_TransparentPlastic");
            Material blackCeramicMaterial = assetManager.GetMaterial("M_BlackCeramic");
            Material silverMaterial = assetManager.GetMaterial("M_Silver");

            Mesh halfSphereMesh = assetManager.GetMesh("HalfSphere");
            Mesh prism = assetManager.GetMesh("Prism");

            float origin = 0.0f;
            float cylinderRadius = 4f;
            float baseHeight = 0.22f;
            float cylinderHeight = 2f;

            float basePositionY = baseHeight;
            float domeCylinderPositionY = basePositionY + baseHeight + cylinderHeight;

            float poleRadius = 0.2f;
            float poleHeight = 0.75f;
            float polePositionY = basePositionY + baseHeight + poleHeight;

            float sphereRadius = 1.2f;
            float spherePositionY = polePositionY + poleHeight + (sphereRadius / 2f);

            float wingWidth = 1.2f;
            float wingHeight = 1.5f;
            float wingLength = 0.05f;

            float leftWingPositionX = -(sphereRadius / 2f) - (wingWidth / 3f);
            float rightWingPositionX = (sphereRadius / 2f) + (wingWidth / 3f);
            float wingPositionY = spherePositionY + (wingHeight / 3f);

            float wingRotationZ = 45f;         // Tilt upward
            float wingRotationX = 180f;        // Flip so that the prism is pointing inward towards GoldenSnitch
            float leftWingRotationY = 180f;    // Flip across Y axis for other side of GoldenSnitch

            float roundDomeTopRadius = 4f;
            float roundDomeTopPositionY = domeCylinderPositionY + (cylinderHeight / 2f) + (roundDomeTopRadius / 2f);

            float roundDomeTopRotationZ = -90f;
            float onePointOneScale = 1.1f;

            /* 
             * Build dome base using cylinder  
             */
            GameObject goldenSnitchBase = MeshBuilder.BuildPrimitiveMesh(PrimitiveType.Cylinder, blackCeramicMaterial);
            goldenSnitchBase.name = "GoldenSnitchBase";

            Vector3 goldenSnitchBasePosition = new Vector3(origin, basePositionY, origin);
            Vector3 goldenSnitchBaseScale = new Vector3(cylinderRadius, baseHeight, cylinderRadius);

            TransformHelper.SetTransforms(goldenSnitchBase, goldenSnitchBasePosition, goldenSnitchBaseScale, Quaternion.identity, goldenSnitch.transform);

            /* 
             * Build dome using transparent cylinder 
             */
            GameObject goldenSnitchDome = MeshBuilder.BuildPrimitiveMesh(PrimitiveType.Cylinder, domeMaterial);
            goldenSnitchDome.name = "GoldenSnitchDome";

            Vector3 goldenSnitchDomePosition = new Vector3(origin, domeCylinderPositionY, origin);
            Vector3 goldenSnitchDomeScale = new Vector3(cylinderRadius, cylinderHeight, cylinderRadius);

            TransformHelper.SetTransforms(goldenSnitchDome, goldenSnitchDomePosition, goldenSnitchDomeScale, Quaternion.identity, goldenSnitch.transform);

            /* 
             * Build dome top using transparent half sphere
             */
            GameObject goldenSnitchDomeTop = MeshBuilder.BuildCustomMesh(halfSphereMesh, domeMaterial);
            goldenSnitchDomeTop.name = "GoldenSnitchDomeTop";

            Vector3 goldenSnitchDomeTopPosition = new Vector3(origin, roundDomeTopPositionY, origin);
            Vector3 goldenSnitchDomeTopScale = new Vector3(roundDomeTopRadius, roundDomeTopRadius, roundDomeTopRadius);

            Quaternion roundDomeTopRotation = Quaternion.Euler(origin, origin, roundDomeTopRotationZ);

            TransformHelper.SetTransforms(goldenSnitchDomeTop, goldenSnitchDomeTopPosition, goldenSnitchDomeTopScale, roundDomeTopRotation, goldenSnitch.transform);

            /* 
             * Build Golden Snitch pole/stand using compressed cylinder
             */
            GameObject goldenSnitchPole = MeshBuilder.BuildPrimitiveMesh(PrimitiveType.Cylinder, domeMaterial);
            goldenSnitchPole.name = "GoldenSnitchPole";

            Vector3 goldenSnitchPolePosition = new Vector3(origin, polePositionY, origin);
            Vector3 goldenSnitchPoleScale = new Vector3(poleRadius, poleHeight, poleRadius);

            TransformHelper.SetTransforms(goldenSnitchPole, goldenSnitchPolePosition, goldenSnitchPoleScale, Quaternion.identity, goldenSnitch.transform);

            /* 
             * Build Golden Snitch orb using sphere 
             */
            GameObject goldenSnitchOrb = MeshBuilder.BuildPrimitiveMesh(PrimitiveType.Sphere, goldMaterial);
            goldenSnitchOrb.name = "GoldenSnitchOrb";

            Vector3 goldenSnitchOrbPosition = new Vector3(origin, spherePositionY, origin);
            Vector3 goldenSnitchOrbScale = new Vector3(sphereRadius, sphereRadius, sphereRadius);

            TransformHelper.SetTransforms(goldenSnitchOrb, goldenSnitchOrbPosition, goldenSnitchOrbScale, Quaternion.identity, goldenSnitch.transform);

            /* 
             * Build wings using flattened prisms
             */
            GameObject goldenSnitchLeftWing = MeshBuilder.BuildCustomMesh(prism, silverMaterial);
            goldenSnitchLeftWing.name = "GoldenSnitchLeftWing";

            Vector3 goldenSnitchLeftWingPosition = new Vector3(leftWingPositionX, wingPositionY, origin);
            Vector3 goldenSnitchLeftWingScale = new Vector3(wingWidth, wingHeight, wingLength);

            Quaternion leftWingRotation = Quaternion.Euler(wingRotationX, leftWingRotationY, wingRotationZ);

            TransformHelper.SetTransforms(goldenSnitchLeftWing, goldenSnitchLeftWingPosition, goldenSnitchLeftWingScale, leftWingRotation, goldenSnitch.transform);

            GameObject goldenSnitchRightWing = MeshBuilder.BuildCustomMesh(prism, silverMaterial);
            goldenSnitchRightWing.name = "GoldenSnitchRightWing";

            Vector3 goldenSnitchRightWingPosition = new Vector3(rightWingPositionX, wingPositionY, origin);
            Vector3 goldenSnitchRightWingScale = new Vector3(wingWidth, wingHeight, wingLength);

            Quaternion rightWingRotation = Quaternion.Euler(wingRotationX, origin, wingRotationZ);

            TransformHelper.SetTransforms(goldenSnitchRightWing, goldenSnitchRightWingPosition, goldenSnitchRightWingScale, rightWingRotation, goldenSnitch.transform);

            // Scale to better match scene scale
            goldenSnitch.transform.localScale = new Vector3(onePointOneScale, onePointOneScale, onePointOneScale);

            return goldenSnitch;
        }
    }
}