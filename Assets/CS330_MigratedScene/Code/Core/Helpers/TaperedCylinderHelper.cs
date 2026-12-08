/*
 * FILE: TaperedCylinderHelper.cs
 * ---------------------------
 * This file contains the implementation of the TaperedCylinderHelper class, which is responsible
 * for calculating the tapered cylinder mesh bounds for collision detection purposes.
 * 
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS 499 - Computer Science Capstone
 *
 * INITIAL VERSION: November 20, 2026
 * LAST REVISED: November 23, 2026
 * 
 * RESPONSIBILITIES:
 * - Calculates the radius of the tapered cylinder at a given height using frustum cone formula.
 * - Calculates the radius of the tapered cylinder's top face.
 * - Calculates the radial ratio between the bottom and top faces of the cylinder.
 */

using UnityEngine;

namespace CS330_MigratedScene.Code.Core.Helpers
{ 
    public static class TaperedCylinderHelper
    {
        /// <summary>
        /// Calculates the radius of a tapered cylinder at a target height.
        /// Uses the formula for a frustum cone to calculate this radius.
        /// </summary>
        /// <param name="targetHeight">Height at which to measure the cylinder's radius.</param>
        /// <param name="scaledCylinderSize">Scaled size of the tapered cylinder.</param>
        /// <param name="cylinderBottom">The Y-coordinate for the bottom of the scaled cylinder mesh.</param>
        /// <param name="ratio">The ratio between the top and the bottom of the cylinder.</param>
        /// <returns>The radius calculated at the desired height.</returns>
        public static float CalculateCylinderRadiusAtTargetHeight(
            float targetHeight, 
            Vector3 scaledCylinderSize, 
            float cylinderBottom, 
            float ratio = 1.0f)
        {
            // Extract scaled base diameter average and height
            float scaledBaseDiameter = (scaledCylinderSize.x + scaledCylinderSize.z) / 2f;
            float scaledHeight = scaledCylinderSize.y;

            // Get scaled top diameter
            float scaledTopDiameter = scaledBaseDiameter * ratio;
            float scaledTopRadius = scaledTopDiameter / 2f;

            // Get bottom radius
            float scaledBaseRadius = scaledBaseDiameter / 2f;

            // Difference between target height and bottom of mesh
            float heightFromBottom = targetHeight - cylinderBottom;

            // Formula for finding radius at target height for frustum cone (same thing as a tapered cylinder):
            // radius(targetHeight) = baseRadius + ((topRadius - baseRadius) / totalHeight) * targetHeight
            float radiusAtTargetHeight = scaledBaseRadius + ((scaledTopRadius - scaledBaseRadius) / scaledHeight) * heightFromBottom;

            // Add offset to prevent spheres from getting too close to glass
            float offset = 0.15f;
            radiusAtTargetHeight -= offset;

            return radiusAtTargetHeight;
        }

        /// <summary>
        /// Calculates the radius of the top face of the raw, unscaled tapered cylinder.
        /// </summary>
        /// <param name="mesh"></param>
        /// <returns>A float representing the tapered cylinder top face radius.</returns>
        public static float CalculateTaperedCylinderTopRadius(Mesh mesh)
        {
            // Get all 3D points/vertices of mesh
            Vector3[] vertices = mesh.vertices;

            // Verify that an empty mesh was not provided
            if (vertices.Length == 0)
            {
                return 0f;
            }

            // Find top Y coordinate of tapered cylinder
            float topY = float.MinValue;

            for (int i = 0; i < vertices.Length; i++)
            {
                if (vertices[i].y > topY)
                {
                    topY = vertices[i].y;
                }
            }

            // Find max distance from center to edge of top face
            float topRadius = 0f;
            // Small offset to ensure potential rounding errors do not skip top vertices
            // Important since custom tapered cylinder mesh was created in the editor and
            // not via code, so there may be very small discrepancies between values.
            const float offset = 0.001f;

            for (int i = 0; i < vertices.Length; i++)
            {
                // Check if vertex's Y position matches the determined top Y coordinate
                if (Mathf.Abs(vertices[i].y - topY) <= offset)
                {
                    // Calculate the distance from the cylinder's center to the outer edge of the top face (radius)
                    float distance = new Vector2(vertices[i].x, vertices[i].z).magnitude;

                    if (distance > topRadius)
                    {
                        topRadius = distance;
                    }
                }
            }
            return topRadius;
        }

        /// <summary>
        /// Calculates the ratio of the top radius to the bottom radius of a tapered cylinder using the provided mesh.
        /// </summary>
        /// <param name="mesh">Mesh representing the geometry of the tapered cylinder.</param>
        /// <returns>A float representing the ratio between the top and bottom radii of the tapered cylinder.</returns>
        public static float CalculateTaperedCylinderRatio(Mesh mesh)
        {
            // Get top radius 
            float topRadius = CalculateTaperedCylinderTopRadius(mesh);
            // Bottom radius is simply half of the average/max diameter
            float bottomRadius = Mathf.Max(mesh.bounds.size.x, mesh.bounds.size.z) / 2f;

            return (topRadius / bottomRadius);
        }
    }
}