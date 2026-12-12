/*
 * FILE: TableBuilder.cs
 * ---------------------------
 * This file contains the implementation of the TableBuilder class, which is responsible
 * for building the root table object for the scene.
 * 
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS 499 - Computer Science Capstone
 *
 * INITIAL VERSION: November 11, 2026
 * LAST REVISED: November 15, 2026
 * 
 * RESPONSIBILITIES:
 * - Constructs root table object for the scene using cube primitive.
 * - Applies appropriate material to the table object.
 */

using UnityEngine;

namespace CS330_MigratedScene.Code.Generation.Builders
{
    using CS330_MigratedScene.Code.Graphics;
    public class TableBuilder
    {
        /// <summary>
        /// Constructs table top object for the scene using a cube primitive.
        /// </summary>
        /// <param name="assetManager"></param>
        /// <returns>Table as a GameObject</returns>
        public GameObject BuildTable(AssetManager assetManager)
        {       
            // Get material object for tabletop
            Material tableWood = assetManager.GetMaterial("M_GlossyWood");
            
            // Call factory method to create cube primitive and assign material
            GameObject table = MeshBuilder.BuildPrimitiveMesh(PrimitiveType.Cube, tableWood, true);
            table.name = "Table";

            return table;
        }
    }
}