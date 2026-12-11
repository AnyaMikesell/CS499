/*
 * FILE: CollisionHelper.cs
 * ---------------------------
 * This file contains the implementation of the CollisionHelper class, which is responsible
 * for detecting collisions.
 * 
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS 499 - Computer Science Capstone
 *
 * INITIAL VERSION: November 20, 2026
 * LAST REVISED: November 23, 2026
 * 
 * RESPONSIBILITIES:
 * - Detect sphere-to-wall collisions.
 * - Detect sphere-to-sphere collisions.
 * - Calculate the degree of overlap for sphere-to-sphere collisions.
 * - Calculate the collision normal.
 */

using CS330_MigratedScene.Code.Simulations;
using UnityEngine;

namespace CS330_MigratedScene.Code.Core.Helpers
{
    public class CollisionHelper
    {
        /// <summary>
        /// Determines whether two spheres intersect based on their positions and radii.
        /// </summary>
        /// <param name="positionOne">The center position of the first sphere.</param>
        /// <param name="radiusOne">The radius of the first sphere.</param>
        /// <param name="positionTwo">The center position of the second sphere.</param>
        /// <param name="radiusTwo">The radius of the second sphere.</param>
        /// <returns>True if the spheres are overlapping; otherwise, false.</returns>
        public static bool CheckSphereSphereCollision(Vector3 positionOne, float radiusOne, Vector3 positionTwo, float radiusTwo)
        {
            // Compare the squared distance to reduce calculations and improve performance
            float radiiSum = radiusOne + radiusTwo;

            float sqrDistance = (positionOne - positionTwo).sqrMagnitude;

            return (sqrDistance < (radiiSum * radiiSum));
        }

        /// <summary>
        /// Checks if the provided sphere is colliding with cylinder walls.
        /// </summary>
        /// <param name="sphere">The WaxSphere which will be checked for collision.</param>
        /// <param name="lavaLamp">The LavaLampData object which is needed to access the cylinder bounds data.</param>
        /// <returns>True if a sphere-wall collision is detected; otherwise, false.</returns>
        public static bool CheckSphereWallCollision(WaxSphere sphere, LavaLampData lavaLamp)
        {
            // Check for sphere-wall collisions between top and bottom of cylinder mesh
            if (CheckTopWallCollision(sphere, lavaLamp) ||
                CheckBottomWallCollision(sphere, lavaLamp))
            {
                return true;
            }

            // Check for sphere-wall collisions between sphere and walls of cylinder mesh
            if (CheckSideWallCollision(sphere, lavaLamp))
            {
                return true;
            }

            return false;
        }

        /// <summary>
        /// Checks if sphere has collided with the top of the lava lamp glass cylinder.
        /// </summary>
        /// <param name="sphere">The wax sphere to check for collision with the top wall.</param>
        /// <param name="lavaLamp">The lava lamp data containing the top position of the glass cylinder.</param>
        /// <returns>true if the top of the wax sphere is at or above the top of the glass cylinder; otherwise, false.</returns>
        public static bool CheckTopWallCollision(WaxSphere sphere, LavaLampData lavaLamp)
        {
            return (sphere.GetTopY() >= lavaLamp.GlassCylinderTop);
        }

        /// <summary>
        /// Checks if sphere has collided with bottom of the lava lamp glass cylinder.
        /// </summary>
        /// <param name="sphere">The wax sphere to check for collision with the bottom wall.</param>
        /// <param name="lavaLamp">The lava lamp data containing the bottom position of the glass cylinder.</param>
        /// <returns>true if the bottom of the wax sphere is at or below the bottom of the glass cylinder; otherwise, false.</returns>
        public static bool CheckBottomWallCollision(WaxSphere sphere, LavaLampData lavaLamp)
        {
            return (sphere.GetBottomY() <= lavaLamp.GlassCylinderBottom);
        }

        /// <summary>
        /// Checks if sphere has collided with the walls of the glass cylinder mesh.
        /// </summary>
        /// <param name="sphere">The WaxSphere to check for collision.</param>
        /// <param name="lavaLamp">The lavaLampData object containing the data for the glass cylinder position and scale.</param>
        /// <returns>true if sphere is colliding with walls of cylinder; otherwise, false.</returns>
        public static bool CheckSideWallCollision(WaxSphere sphere, LavaLampData lavaLamp)
        {
            // Calculate cylinder radius at sphere height to enable side wall collision checks
            float cylinderRadius = TaperedCylinderHelper.CalculateCylinderRadiusAtTargetHeight(
                sphere.Position.y,
                lavaLamp.ScaledGlassCylinderSize,
                lavaLamp.GlassCylinderBottom,
                lavaLamp.TaperedCylinderRatio);

            // Maximum distance allowed betweeen sphere center and cylinder wall
            float maxDistancePermitted = cylinderRadius - sphere.Radius;

            // If the permitted distance is 0 or lower, than the sphere is too large and is colliding with the wall
            if (maxDistancePermitted <= 0.0f)
            {
                return true;
            }

            // Calculate squared distance between center of cylinder and sphere center
            float distanceX = sphere.Position.x - lavaLamp.GlassCylinderLocalPosition.x;
            float distanceZ = sphere.Position.z - lavaLamp.GlassCylinderLocalPosition.z;
            float sqrDistanceFromCenter = (distanceX * distanceX) + (distanceZ * distanceZ);

            // If sphere exceeds cylinder radius at its current height, it is colliding
            return (sqrDistanceFromCenter >= (maxDistancePermitted * maxDistancePermitted));
        }

        /// <summary>
        /// Calculates the degree of overlap if two spheres are determined to be colliding.
        /// </summary>
        /// <param name="positionOne">Position of first WaxSphere.</param>
        /// <param name="radiusOne">Radius of first WaxSphere.</param>
        /// <param name="positionTwo">Position of second WaxSphere.</param>
        /// <param name="radiusTwo">Radius of second WaxSphere.</param>
        /// <returns>Float representing degree of overlap between the two spheres.</returns>
        public static float CalculateSphereOverlap(Vector3 positionOne, float radiusOne, Vector3 positionTwo, float radiusTwo)
        {
            float minDistancePermitted = radiusOne + radiusTwo;

            float distance = Vector3.Distance(positionOne, positionTwo);

            float overlap = minDistancePermitted - distance;

            return Mathf.Max(0f, overlap);
        }

        /// <summary>
        /// Calculates the normalized collision overlap between two positions in 3D space.
        /// </summary>
        /// <param name="positionOne">The first object's position.</param>
        /// <param name="positionTwo">The second object's position.</param>
        /// <returns>A Vector3 representing the normalized collision overlap between the two positions.</returns>
        public static Vector3 CalculateCollisionNormal(Vector3 positionOne, Vector3 positionTwo)
        {
            return (positionTwo - positionOne).normalized;
        }
    }
}