/*
 * FILE: MeshHelper.cs
 * ---------------------------
 * This file contains the implementation of the static MeshHelper class, which is responsible
 * for calculating object positions and sizes. The purpose of this class to reduce redundant code
 * and enable more transparent positioning logic.
 * 
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS 499 - Computer Science Capstone
 *
 * INITIAL VERSION: November 16, 2026
 * LAST REVISED: November 23, 2026
 * 
 * RESPONSIBILITIES:
 * - Calculate the size of scaled objects within the scene.
 * - Calculate the top and bottom positions of a scaled mesh.
 */

using UnityEngine;

namespace CS330_MigratedScene.Code.Core.Helpers
{
    public static class MeshHelper
    {
        /// <summary>
        /// Calculates the size for a scaled mesh.
        /// </summary>
        /// <param name="gameObject">The GameObject whose mesh is to be measured.</param>
        /// <returns>Vector3 scaled mesh size.</returns>
        public static Vector3 CalculateScaledMeshSize(GameObject gameObject)
        {
            // Get object's existing meshFilter without cloning it in memory, and ensure it is not null
            if (gameObject.TryGetComponent<MeshFilter>(out MeshFilter meshFilter) && meshFilter.sharedMesh != null)
            {
                // Get the original mesh dimensions (before scaling)
                Vector3 meshSize = meshFilter.sharedMesh.bounds.size;

                // Get the scaled mesh dimensions by multiplying by transform.lossyScale
                Vector3 scaledMeshSize = Vector3.Scale(meshSize, gameObject.transform.lossyScale);

                return scaledMeshSize;
            }

            return Vector3.zero;
        }

        /// <summary>
        /// Calculates the vertical bounds of a scaled mesh.
        /// </summary>
        /// <param name="objectPosition">Position of the mesh to be measured.</param>
        /// <param name="scaledHeight">The Y-coordinate for the scaled mesh size.</param>
        /// <returns>The upper and lower bounds of the mesh.</returns>
        public static (float objectTop, float objectBottom) CalculateScaledMeshVerticalBounds(Vector3 objectPosition, float scaledHeight)
        {
            // Calculate the position for the top and bottom of the mesh
            // Assumes that the mesh's pivot point is approximately centered
            float objectTop = objectPosition.y + (scaledHeight / 2f);
            float objectBottom = objectPosition.y - (scaledHeight / 2f);

            return (objectTop, objectBottom);
        }
    }
}
