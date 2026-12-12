/*
 * FILE: SwordBuilder.cs
 * ---------------------------
 * This file contains the implementation of the SwordBuilder class, which is responsible
 * for building the sword scene object.
 * 
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS 499 - Computer Science Capstone
 *
 * INITIAL VERSION: November 13, 2026
 * LAST REVISED: November 17, 2026
 * 
 * RESPONSIBILITIES:
 * - Constructs the sword object using a combination of primitive shapes and custom meshes.
 * - Applies appropriate transformations and materials to the sword object.
 */

using UnityEngine;

namespace CS330_MigratedScene.Code.Generation.Builders
{
    using CS330_MigratedScene.Code.Core.Helpers;
    using CS330_MigratedScene.Code.Graphics;
    public class SwordBuilder
    {
        /// <summary>
        /// Constructs sword object using a combination of primitive shapes and custom meshes.
        /// </summary>
        /// <param name="assetManager">Needed to access materials and meshes to create object.</param>
        /// <param name="parent">Parent transform to which the sword will be attached.</param>
        /// <returns>Sword as a GameObject</returns>
        public GameObject BuildSword(AssetManager assetManager)
        {
            // Reusable constants
            // Values chosen based on visual outputs
            float handleLength = 3.15f;
            float handleRadius = 0.25f;
            float guardLength = 0.15f;
            float guardWidth = 0.6f;
            float guardHeight = 0.4f;
            float armWidth = 1.6f;
            float armRadius = 0.15f;
            float bladeLength = 0.5f;
            float bladeWidth = 0.08f;
            float bladeHeight = 6f;

            float ninetyDegreeRotation = 90f;
            float fortyFiveDegreeRotation = 45f;
            float noRotation = 0f;

            float origin = 0f;
            float onePointZeroFiveScale = 1.05f;

            // Root sword object/container
            GameObject sword = new GameObject("Sword");

            // Get material for sword handle
            Material handleMaterial = assetManager.GetMaterial("M_SwordHandle");

            // Get material for blade
            Material bladeMaterial = assetManager.GetMaterial("M_Silver");

            // Get Mesh objects needed 
            Mesh prism = assetManager.GetMesh("Prism");

            /*
             * Build capsule for handle itself
             */

            GameObject swordHandle = MeshBuilder.BuildPrimitiveMesh(PrimitiveType.Capsule, handleMaterial);
            swordHandle.name = "SwordHandle";

            Vector3 swordHandleScale = new Vector3(handleLength, handleRadius, handleRadius);

            Quaternion swordHandleRotation = Quaternion.Euler(ninetyDegreeRotation, ninetyDegreeRotation, noRotation);

            TransformHelper.SetTransforms(swordHandle, Vector3.zero, swordHandleScale, swordHandleRotation, sword.transform);

            /*
             * Build handle guard using flattened cylinder
             */

            GameObject swordHandleGuard = MeshBuilder.BuildPrimitiveMesh(PrimitiveType.Cylinder, handleMaterial);
            swordHandleGuard.name = "SwordHandleGuard";

            Vector3 swordHandleGuardScale = new Vector3(guardWidth, guardHeight, guardLength);

            float guardZ = (swordHandleScale.x / 2f) + (swordHandleGuardScale.z / 4f);

            Vector3 swordHandleGuardPosition = new Vector3(origin, origin, guardZ);

            Quaternion swordHandleGuardRotation = Quaternion.Euler(ninetyDegreeRotation, noRotation, noRotation);

            TransformHelper.SetTransforms(swordHandleGuard, swordHandleGuardPosition, swordHandleGuardScale, swordHandleGuardRotation, sword.transform);

            /*
             * Build left handle arm using capsule
             */

            GameObject leftGuardArm = UnityEngine.Object.Instantiate(swordHandle);
            leftGuardArm.name = "LeftGuardArm";

            Vector3 guardArmScale = new Vector3(armWidth, armRadius, armRadius);

            float leftArmX = -(guardArmScale.x / 2f) - (swordHandleScale.z / 4f);
            float guardArmZ = guardZ - (swordHandleGuardScale.y);

            Vector3 leftGuardArmPosition = new Vector3(leftArmX, origin, guardArmZ);

            Quaternion guardArmRotation = Quaternion.Euler(ninetyDegreeRotation, noRotation, noRotation);

            TransformHelper.SetTransforms(leftGuardArm, leftGuardArmPosition, guardArmScale, guardArmRotation, sword.transform);

            /*
             * Build right handle arm using capsule
             */
            GameObject rightGuardArm = UnityEngine.Object.Instantiate(swordHandle);
            rightGuardArm.name = "RightGuardArm";

            Vector3 rightGuardArmPosition = new Vector3(-leftArmX, origin, guardArmZ);

            TransformHelper.SetTransforms(rightGuardArm, rightGuardArmPosition, guardArmScale, guardArmRotation, sword.transform);

            /*
             * Build blade using prism
             */

            GameObject swordBlade = MeshBuilder.BuildCustomMesh(prism, bladeMaterial);
            swordBlade.name = "SwordBlade";
            
            Vector3 swordBladeScale = new Vector3(bladeLength, bladeHeight, bladeWidth);

            // Determine Z position for blade - should come out of end of handle in positive Z direction
            float bladeZ = swordHandleGuardPosition.z + (swordHandleGuardScale.y) + (swordBladeScale.y / 2f);
            
            // Position sword blade to come out of handle
            Vector3 swordBladePosition = new Vector3(origin, origin, bladeZ);

            // Flip the blade so that it is horizontal, and turn onto side
            Quaternion bladeRotation = Quaternion.Euler(ninetyDegreeRotation, fortyFiveDegreeRotation, fortyFiveDegreeRotation);

            TransformHelper.SetTransforms(swordBlade, swordBladePosition, swordBladeScale, bladeRotation, sword.transform);

            // Scale sword as a whole to better match original scene
            sword.transform.localScale = new Vector3(onePointZeroFiveScale, onePointZeroFiveScale, onePointZeroFiveScale);

            return sword;
        }
    }
}
