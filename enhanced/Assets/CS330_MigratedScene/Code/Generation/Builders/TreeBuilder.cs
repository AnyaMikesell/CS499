/*
 * FILE: TreeBuilder.cs
 * ---------------------------
 * This file contains the implementation of the TreeBuilder class, which is responsible
 * for building the small decorative tree scene object.
 * 
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS 499 - Computer Science Capstone
 *
 * INITIAL VERSION: November 13, 2026
 * LAST REVISED: November 17, 2026
 * 
 * RESPONSIBILITIES:
 * - Constructs the Christmas tree decoration object using a custom cone mesh.
 * - Applies appropriate transformations and materials to the tree object.
 */

using UnityEngine;

namespace CS330_MigratedScene.Code.Generation.Builders
{
    using CS330_MigratedScene.Code.Core.Helpers;
    using CS330_MigratedScene.Code.Graphics;
    public class TreeBuilder
    {
        private float m_origin = 0f;

        /// <summary>
        /// Constructs the Christmas tree decoration using the cone primitive.
        /// </summary>
        /// <param name="assetManager"></param>
        /// <returns>Tree as a GameObject</returns>
        public GameObject BuildTree(AssetManager assetManager)
        {
            // create empty gameobject
            GameObject treeDecoration = new GameObject("Tree");

            // Get cone mesh
            Mesh coneMesh = assetManager.GetMesh("Cone");

            // Get material for tree
            Material treeMaterial = assetManager.GetMaterial("M_Tree");

            float treeHeight = 5.0f;
            float treeRadius = 3.0f;
            float treePositionY = treeHeight / 2f;

            // Build tree object
            GameObject tree = MeshBuilder.BuildCustomMesh(coneMesh, treeMaterial);
            tree.name = "TreeCone";

            // Set position and scale of tree
            Vector3 position = new Vector3(m_origin, treePositionY, m_origin);
            Vector3 scale = new Vector3(treeRadius, treeHeight, treeRadius);

            // Situate as child of treeDecoration
            TransformHelper.SetTransforms(tree, position, scale, Quaternion.identity, treeDecoration.transform);

            return treeDecoration;
        }        
    }
}
