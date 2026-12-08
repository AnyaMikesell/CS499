/*
 * FILE: MeshBuilder.cs
 * ---------------------------
 * This file contains the implementation of the MeshBuilder class, which is responsible
 * for building the scene meshes. This is a helper class designed to limit redundant code
 * through factory methods that build and return the desired shape mesh.
 * 
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS 499 - Computer Science Capstone
 *
 * INITIAL VERSION: November 11, 2026
 * LAST REVISED: November 14, 2026
 * 
 * RESPONSIBILITIES:
 * - Build primitive shape meshes.
 * - Build custom shape meshes.
 * - Return the GameObjects.
 */

using UnityEngine;

namespace CS330_MigratedScene.Code.Graphics
{
    public static class MeshBuilder
    {
        /// <summary>
        /// Factory method: creates Primitive shapes based on provided attributes.
        /// </summary>
        /// <param name="primitiveType">Primitive shape mesh to be created.</param>
        /// <param name="material">The material object to be applied to the primitive.</param>
        /// <returns>Completed primitive as a GameObject.</returns>
        public static GameObject BuildPrimitiveMesh(PrimitiveType primitiveType, Material material, bool removeCollider = true)
        {
            // Create primitive shape
            GameObject primitiveMesh = GameObject.CreatePrimitive(primitiveType);

            // Get the object's existing MeshRenderer
            MeshRenderer meshRenderer = primitiveMesh.GetComponent<MeshRenderer>();

            // Verify meshRenderer and material are not null before applying material
            if (meshRenderer != null && material != null) 
            { 
                meshRenderer.sharedMaterial = material; 
            }

            // Remove collider if true to reduce memory overhead
            if (removeCollider)
            {
                Collider collider = primitiveMesh.GetComponent<Collider>();

                // Verify it exists before removing it
                if (collider != null)
                {
                    UnityEngine.Object.Destroy(collider);
                }
            }

            return primitiveMesh;
        }

        /// <summary>
        /// Factory method: creates custom shape meshes based on provided attributes.
        /// </summary>
        /// <param name="mesh">The 3D shape mesh to be created.</param>
        /// <param name="material">The material object to be applied to the object.</param>
        /// <returns>Created custom mesh as a GameObject.</returns>
        public static GameObject BuildCustomMesh(Mesh mesh, Material material)
        {
            // Create custom shape mesh
            GameObject customMesh = new GameObject(mesh.name);

            // Custom meshes don't have a MeshFilter; add one
            MeshFilter meshFilter = customMesh.AddComponent<MeshFilter>();

            // Set MeshFilter component - necessary for materials
            meshFilter.sharedMesh = mesh;

            // Add a MeshRenderer
            MeshRenderer meshRenderer = customMesh.AddComponent<MeshRenderer>();

            // Only apply Material if meshRenderer and material exist
            if (meshRenderer != null && material != null)
            {
                meshRenderer.sharedMaterial = material;
            }

            return customMesh;
        }
    }
}
