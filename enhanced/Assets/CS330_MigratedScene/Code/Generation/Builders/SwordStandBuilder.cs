/*
 * FILE: SwordStandBuilder.cs
 * ---------------------------
 * This file contains the implementation of the SwordStandBuilder class, which is responsible
 * for building the sword stand scene object.
 * 
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS 499 - Computer Science Capstone
 *
 * INITIAL VERSION: November 13, 2026
 * LAST REVISED: November 17, 2026
 * 
 * RESPONSIBILITIES:
 * - Constructs the sword stand object using multiple cube primitives.
 * - Applies appropriate transformations and materials to the sword stand object.
 */

using UnityEngine;

namespace CS330_MigratedScene.Code.Generation.Builders
{
    using CS330_MigratedScene.Code.Core.Helpers;
    using CS330_MigratedScene.Code.Graphics;
    public class SwordStandBuilder
    {
        /// <summary>
        /// Constructs the sword stand object using cube primitives.
        /// </summary>
        /// <param name="assetManager"></param>
        /// <returns>SwordStand as a GameObject</returns>
        public GameObject BuildSwordStand(AssetManager assetManager)
        {
            // Define base sizes for the swordStand components
            // Allows relative positioning to reduce redundancies and ease development
            float cubeThickness = 0.5f;           // Square face value for cubes
            float standWidth = 2.0f;              // X-length for front and back horizontal cubes
            float backPostHeight = 2.0f;
            float frontPostHeight = 2.5f;

            float armLength = 2.0f;               // Z-length for side arm cubes
            float origin = 0.0f;

            float horizontalBackCubePositionY = cubeThickness / 2f;

            float backPostY = (backPostHeight / 2f);                                        // Moved up to accomodate post height so bottom is at origin
            float backPostX = -(standWidth / 2f) - horizontalBackCubePositionY;             // Initial position is on the left since left side is built first
            float frontPostY = (frontPostHeight / 2f);                                      // Moved up by half its height so bottom is at origin
            float armY = (backPostY * 2f) - horizontalBackCubePositionY;   // Need to sit on top of back left posts

            float horizontalFrontCubePositionY = (frontPostY * 2f) - horizontalBackCubePositionY;

            // Create root swordStand object
            GameObject swordStand = new GameObject("SwordStand");

            Material matteWood = assetManager.GetMaterial("M_MatteWood");

            /*
             * Build first cube for the stand -- horizontal back rectangle
             */

            GameObject horizontalBackCube = MeshBuilder.BuildPrimitiveMesh(PrimitiveType.Cube, matteWood);
            horizontalBackCube.name = "HorizontalBackCube";

            // Values are arbitrary and visually chosen to match scale of scene
            Vector3 horizontalCubeScale = new Vector3(standWidth, cubeThickness, cubeThickness);
            Vector3 horizontalCubePosition = new Vector3(origin, horizontalBackCubePositionY, origin);

            TransformHelper.SetTransforms(horizontalBackCube, horizontalCubePosition, horizontalCubeScale, Quaternion.identity, swordStand.transform);

            /*
             * Build second cube for the stand -- vertical back left post
             */

            // Set scale and position; must be taller than first cube (proportions are essentially flipped vertically)
            Vector3 backPostScale = new Vector3(cubeThickness, backPostHeight, cubeThickness);

            Vector3 backLeftPostPosition = new Vector3(backPostX, backPostY, origin);

            // Clone the first rectangle to improve memory use and simultaneously set transforms 
            GameObject backLeftPost = BuildClonedRectangle(horizontalBackCube, backLeftPostPosition, backPostScale, swordStand.transform);
            backLeftPost.name = "BackLeftPost";

            /*
             * Build third cube for the stand -- Vertical back right post
             */

            // Positioned to the right side of the back horizontal cube (negate left X position to move to right side)
            Vector3 backRightPostPosition = new Vector3(-backPostX, backPostY, origin);

            GameObject backRightPost = BuildClonedRectangle(horizontalBackCube, backRightPostPosition, backPostScale, swordStand.transform);
            backRightPost.name = "BackRightPost";

            /*
             * Build fourth cube for the stand -- horizontal left arm
             */

            // Define the scale for the horizontal arms
            Vector3 armScale = new Vector3(cubeThickness, cubeThickness, armLength);

            float leftArmX = backLeftPostPosition.x;

            // Z position is arm length minus the thickness of the cube
            // End of arm sits flush on top of back left post and comes forward
            float armZ = backLeftPostPosition.z - (armLength / 2f) - (backPostScale.z / 2f);

            Vector3 leftArmPosition = new Vector3(leftArmX, armY, armZ);

            // Create object and set transforms
            GameObject leftArm = BuildClonedRectangle(horizontalBackCube, leftArmPosition, armScale, swordStand.transform);
            leftArm.name = "LeftArm";

            /*
             * Build fifth cube for the stand -- horizontal right arm
             */

            // Positioned to right side, sitting flush on top of back right post and coming forward
            Vector3 rightArmPosition = new Vector3(-leftArmX, armY, armZ);

            GameObject rightArm = BuildClonedRectangle(horizontalBackCube, rightArmPosition, armScale, swordStand.transform);
            rightArm.name = "RightArm";

            /*
             * Build sixth cube for the stand -- vertical front left post
             */

            Vector3 frontPostScale = new Vector3(cubeThickness, frontPostHeight, cubeThickness);

            float frontLeftPostX = backLeftPostPosition.x;

            // Sits flush against front face of left arm
            float frontPostZ = leftArmPosition.z - (armScale.z / 2f) - (cubeThickness / 2f);

            Vector3 frontLeftPostPosition = new Vector3(frontLeftPostX, frontPostY, frontPostZ);

            GameObject frontLeftPost = BuildClonedRectangle(horizontalBackCube, frontLeftPostPosition, frontPostScale, swordStand.transform);
            frontLeftPost.name = "FrontLeftPost";

            /*
             * Build seventh cube for the stand -- vertical front right post
             */

            // Positioned to right side, sitting flush against front face of right arm
            Vector3 frontRightPostPosition = new Vector3(-frontLeftPostX, frontPostY, frontPostZ);

            GameObject frontRightPost = BuildClonedRectangle(horizontalBackCube, frontRightPostPosition, frontPostScale, swordStand.transform);
            frontRightPost.name = "FrontRightPost";

            /*
             * Build eighth cube for the stand -- horizontal front rectangle
             */

            // Positioned in between top of front posts; same scale as back horizontal cube
            Vector3 horizontalFrontCubePosition = new Vector3(origin, horizontalFrontCubePositionY, frontLeftPostPosition.z);

            GameObject horizontalFrontCube= BuildClonedRectangle(horizontalBackCube, horizontalFrontCubePosition, horizontalCubeScale, swordStand.transform);
            horizontalFrontCube.name = "HorizontalFrontCube";

            return swordStand;
        }

        /// <summary>
        /// Helper function: Constructs the cloned rectangular cubes to reduce redundancies
        /// </summary>
        /// <param name="scale">Scale for rectangle.</param>
        /// <param name="localPosition">Local position for scale, relative to parent.</param>
        /// <param name="parent">Parent Transform to which rectangular cube will be attached.</param>
        /// <returns>Constructed GameObject</returns>
        private GameObject BuildClonedRectangle(GameObject cloneObject, Vector3 localPosition, Vector3 scale, Transform parent)
        {
            // Clones initial GameObject rather than creating a new one since they share the same shape and material
            GameObject woodRectangle = UnityEngine.Object.Instantiate(cloneObject);
            
            TransformHelper.SetTransforms(woodRectangle, localPosition, scale, Quaternion.identity, parent);

            return woodRectangle;
        }
    }
}
