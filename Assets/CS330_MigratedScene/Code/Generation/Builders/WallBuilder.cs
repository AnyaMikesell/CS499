/*
 * FILE: WallBuilder.cs
 * ---------------------------
 * This file contains the implementation of the WallBuilder class, which is responsible
 * for building the back wall for the scene.
 * 
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS 499 - Computer Science Capstone
 *
 * INITIAL VERSION: November 11, 2026
 * LAST REVISED: November 15, 2026
 * 
 * RESPONSIBILITIES:
 * - Constructs back wall for the scene using a qaud primitive.
 * - Applies appropriate material to the wall.
 */

using UnityEngine;

namespace CS330_MigratedScene.Code.Generation.Builders
{
    using CS330_MigratedScene.Code.Graphics;
    public class WallBuilder
    {
        /// <summary>
        /// Constructs the back wall for the scene using a quad primitive.
        /// </summary>
        /// <param name="asetManager"></param>
        /// <returns>Wall as a GameObject</returns>
        public GameObject BuildWall(AssetManager assetManager)
        {
            // Get the material object for the wall
            Material stucco = assetManager.GetMaterial("M_Stucco");

            // Build the wall object using optimized quad primitive and set material for object
            GameObject wall = MeshBuilder.BuildPrimitiveMesh(PrimitiveType.Quad, stucco, true);
            wall.name = "Wall";

            return wall;
        }
    }
}
