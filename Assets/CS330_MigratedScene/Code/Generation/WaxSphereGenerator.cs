/*
 * FILE: WaxSphereGenerator.cs
 * ---------------------------
 * This file contains the implementation of the WaxSphereGenerator class, which is responsible
 * for procedurally generating the wax spheres for the lava lamp object.
 * 
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS 499 - Computer Science Capstone
 *
 * INITIAL VERSION: November 20, 2026
 * LAST REVISED: December 09, 2026
 * 
 * RESPONSIBILITIES:
 * - Randomly generates a set number of lava lamp wax spheres to create.
 * - Randomly generates sizes for lava lamp wax spheres.
 * - Randomly generates positions at which to place the lava lamp wax spheres.
 */

using UnityEngine;
using System.Collections.Generic;

namespace CS330_MigratedScene.Code.Generation
{
    using CS330_MigratedScene.Code.Core;
    using CS330_MigratedScene.Code.Core.Helpers;
    using CS330_MigratedScene.Code.Graphics;
    using CS330_MigratedScene.Code.Simulations;

    public class WaxSphereGenerator
    {
        // Minimum number of wax spheres required
        private readonly int m_minSpheres = 5;

        // Maximum number of wax spheres allowed at any given time
        private readonly int m_maxSpheres = 15;

        /// <summary>
        /// Uses procedural generation to build and place the wax spheres within the lava lamp glass cylinder.
        /// </summary>
        /// <param name="lavaLamp">The LavaLampData object enabling access to all relevant data for the lava lamp.</param>
        /// <param name="parent">The parent transform to which the spheres will be attached/grouped.</param>
        /// <param name="material">The desired material that will be applied to each sphere.</param>
        /// <param name="numWaxSpheres">Optional integer value representing the number of wax spheres to generate.</param>
        /// <remarks>numWaxSpheres parameter is needed to enable automated performance testing.</remarks>
        public void GenerateWaxSpheres(LavaLampData lavaLamp, Transform parent, Material material, int numWaxSpheres = -1)
        {
            // Verify list is empty before proceeding
            lavaLamp.WaxSpheresList.Clear();

            if (numWaxSpheres <= 0)
            {
                // Retrieve random number of spheres to generate
                numWaxSpheres = UnityEngine.Random.Range(m_minSpheres, m_maxSpheres);
            }

            for (int i = 0; i < numWaxSpheres; i++)
            {
                // Create sphere mesh
                GameObject sphereObject = MeshBuilder.BuildPrimitiveMesh(PrimitiveType.Sphere, material, true);
                sphereObject.name = $"Sphere{i + 1}";

                // Generate a random size for the sphere 
                Vector3 sphereScale = GenerateRandomSphereSize(lavaLamp.MinSphereRadius, lavaLamp.MaxSphereRadius);

                // Generate a random position within the cylinder in which to place the sphere
                Vector3 position = GenerateWaxSpherePosition(lavaLamp, sphereScale);

                // Set the transforms
                TransformHelper.SetTransforms(sphereObject, position, sphereScale, Quaternion.identity, parent);

                float radius = Mathf.Max(sphereScale.x, sphereScale.y, sphereScale.z) / 2f;

                // Create new WaxSphere instance and set values
                WaxSphere sphere = new WaxSphere(sphereObject, sphereScale, position, radius);

                // Add to list of wax sphere GameObjects
                lavaLamp.WaxSpheresList.Add(sphere);
            }
        }

        /// <summary>
        /// Generates a random position for a wax sphere within the bounds of a tapered glass cylinder, ensuring no
        /// overlap with existing spheres.
        /// </summary>
        /// <param name="lavaLamp">The LavaLampData object needed to access lavaLamp data.</param>
        /// <param name="sphereScale">The size of the wax sphere.</param>
        /// <returns>Vector3 position for the wax sphere.</returns>
        private Vector3 GenerateWaxSpherePosition(LavaLampData lavaLamp, Vector3 sphereScale)
        {
            float randomHeight = 0f;
            float radiusAtHeight = 0f;

            // Initialize loop variable
            bool willSphereFit = false;

            // Variable to prevent potentially infinite loop
            int attempts = 0;

            while (!willSphereFit && attempts < 50)
            {
                // Get a random height within the cylinder at which to place the sphere
                randomHeight = GenerateRandomHeight(lavaLamp.GlassCylinderTop, lavaLamp.GlassCylinderBottom, sphereScale);

                // Calculate cylinder radius at generated height
                radiusAtHeight = TaperedCylinderHelper.CalculateCylinderRadiusAtTargetHeight(
                    randomHeight, 
                    lavaLamp.ScaledGlassCylinderSize, 
                    lavaLamp.GlassCylinderBottom, 
                    lavaLamp.TaperedCylinderRatio);

                // Verify that the sphere will fit at this position
                willSphereFit = WillSphereFit(radiusAtHeight, sphereScale);

                attempts++;
            }

            // Check if too many attempts were made to retrieve a valid height
            if (attempts == 50)
            {
                Debug.LogWarning("Limit reached for sphere height generation attempts.");
            }

            // Clamp to prevent negative radius values
            float radiusX = Mathf.Max(0f, radiusAtHeight - (sphereScale.x / 2f));
            float radiusZ = Mathf.Max(0f, radiusAtHeight - (sphereScale.z / 2f));

            // Initialize spherePosition & loop variable
            Vector3 spherePosition = Vector3.zero;
            bool isPositionOpen = false;

            // Prevent potentially infinite loop
            int loops = 0;

            while (!isPositionOpen && loops < 50)
            {
                // Generate random X and Z positions within circumference of cylinder
                // Random.insideUnitCircle returns random Vector2 point inside/on perimeter of a circle
                Vector2 twoPointPosition = UnityEngine.Random.insideUnitCircle * Mathf.Min(radiusX, radiusZ);

                // Extract X and Z positions
                float positionX = twoPointPosition.x;
                float positionZ = twoPointPosition.y;

                spherePosition = new Vector3(positionX, randomHeight, positionZ);

                // Calculate average radius
                float sphereRadiusAverage = Mathf.Max(sphereScale.x, sphereScale.y, sphereScale.z) / 2f;

                // Verify that there isn't already a sphere at this position
                if (IsPositionOpen(lavaLamp.WaxSpheresList, spherePosition, sphereRadiusAverage))
                {
                    isPositionOpen = true;
                }

                loops++;
            }

            int i = 0;

            // Handle too many loop attempts to avoid too many overlapping spheres
            if (loops == 50)
            {
                //Debug.LogWarning("Limit reached for sphere positioning attempts. Manually altering position.");

                // Offset for adjusting position if sphere is towards bottom/larger part of cylinder
                float smallOffset = radiusAtHeight / 5;

                // Offset for adjusting position if sphere is towards top/smaller part of cylinder
                float largeOffset = radiusAtHeight / 3;

                // This will alternate which direction the sphere is repositioned in (left and down, or right and up)
                // For large offset, ensure sphere is already positioned at or below glassCylinder vertical center
                // so that it doesn't move too far to one side
                if (spherePosition.y <= lavaLamp.GlassCylinderLocalPosition.y)
                {
                    // If i is odd and moving sphere down and to the left by 0.5 will NOT cause it to exceed lamp boundaries,
                    // move it to the left
                    // When moving down, radius increases, so X only needs to consider the smaller, current radius
                    if (i % 2 != 0 &&
                        ((spherePosition.x - largeOffset - (sphereScale.x / 2)) > (lavaLamp.GlassCylinderLocalPosition.x - radiusAtHeight)) &&
                        ((spherePosition.y - largeOffset - (sphereScale.y / 2)) > lavaLamp.GlassCylinderBottom))
                    {
                        spherePosition.x -= largeOffset;
                        spherePosition.y -= largeOffset;
                    }
                }

                // For small offset, ensure sphere is already positioned at or above glassCylinder vertical center
                else if (spherePosition.y >= lavaLamp.GlassCylinderLocalPosition.y)
                {
                    // If i is even and moving sphere up and to the right will not cause it to exceed lamp boundaries,
                    // move it to the right
                    // When moving up, radius decreases, so X must take into consideration the smaller estimated radius
                    if (i % 2 == 0 &&
                        ((spherePosition.y + smallOffset + (sphereScale.y / 2)) < lavaLamp.GlassCylinderTop) &&
                        ((spherePosition.x + smallOffset + (sphereScale.x / 2)) < (lavaLamp.GlassCylinderLocalPosition.x + (radiusAtHeight / 2))))
                    {
                        spherePosition.x += smallOffset;
                        spherePosition.y += smallOffset;
                    }
                }
                i++;
            }

            return spherePosition;
        }

        /// <summary>
        /// Generates a random viable height position within the cylinder based on the specific sphere height.
        /// </summary>
        /// <param name="cylinderTop">The upper vertical limit of the cylinder.</param>
        /// <param name="cylinderBottom">The lower vertical limit of the cylinder.</param>
        /// <param name="sphereScale">The scale of the sphere used to offset the height bounds.</param>
        /// <returns>Random height value within the viable vertical bounds of the cylinder.</returns>
        private float GenerateRandomHeight(float cylinderTop, float cylinderBottom, Vector3 sphereScale)
        {
            // Height range bounds based on sphere size and cylinder size
            // Sphere pivot is centered so radius = 1/2 diameter/scale
            float lowerBound = (sphereScale.y / 2f) + cylinderBottom;
            float upperBound = cylinderTop - (sphereScale.y / 2f);

            // Random height selection
            float randomHeight = UnityEngine.Random.Range(lowerBound, upperBound);

            return randomHeight;
        }

        /// <summary>
        /// Generates a random sphere size based on the minimum and maximum permitted radius values.
        /// </summary>
        /// <param name="minimum">The maximum sphere radius possible at the top of the cylinder.</param>
        /// <param name="maximum">The maximum sphere radius possible at the bottom of the cylinder.</param>
        /// <returns>Vector3 sphere size</returns>
        private Vector3 GenerateRandomSphereSize(float minimum, float maximum)
        {
            // Generate random values for X, Y, and Z
            // Real wax blobs often are longer than they are round
            // So they should be at least as tall as they are round, or taller
            float radiusScale = UnityEngine.Random.Range(minimum, maximum);
            float scaleY = UnityEngine.Random.Range(radiusScale, maximum);

            return new Vector3(radiusScale, scaleY, radiusScale);
        }

        /// <summary>
        /// Determines whether a sphere, given its scale, can fit within a mesh at a specified radius.
        /// </summary>
        /// <param name="meshRadius">The radius of the mesh at the target height.</param>
        /// <param name="sphereScale">The sphere size.</param>
        /// <returns>True if the sphere fits within the mesh; otherwise, false.</returns>
        private bool WillSphereFit(float meshRadius, Vector3 sphereScale)
        {
            // Verify that the meshRadius at the desired height is at least the same size
            // as the sphere radius for both the X and the Z axes.
            return ((meshRadius >= (sphereScale.x / 2f)) && (meshRadius >= (sphereScale.z / 2f)));
        }

        /// <summary>
        /// Determines if there is already a sphere/inner object at the randomly generated position.
        /// Used to prevent spheres from generating on top of one another.
        /// </summary>
        /// <param name="newPosition">The proposed position for the new sphere.</param>
        /// <param name="newSphereRadius">The new sphere's radius.</param>
        /// <returns>True if there are no pre-existing spheres at the proposed position; otherwise, false.</returns>
        private bool IsPositionOpen(List<WaxSphere> waxSpheres, Vector3 newPosition, float newSphereRadius)
        {
            // Compare proposed sphere position against each existing sphere position
            foreach (WaxSphere sphere in waxSpheres)
            {
                // Prevent overlap in the initial placement of spheres
                if (CollisionHelper.CheckSphereSphereCollision(newPosition, newSphereRadius, sphere.Position, sphere.Radius))
                {
                    return false;
                }
            }
            return true;
        }
    }
}