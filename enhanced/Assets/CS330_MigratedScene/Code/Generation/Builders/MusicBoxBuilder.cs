/*
 * FILE: MusicBoxBuilder.cs
 * ---------------------------
 * This file contains the implementation of the MusicBoxBuilder class, which is responsible
 * for building the music box object.
 * 
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS 499 - Computer Science Capstone
 *
 * INITIAL VERSION: November 13, 2026
 * LAST REVISED: November 18, 2026
 * 
 * RESPONSIBILITIES:
 * - Constructs the music box object using a basic cube.
 * - Applies appropriate transformations, materials, and decals to the music box.
 */

namespace CS330_MigratedScene.Code.Generation.Builders
{
    using CS330_MigratedScene.Code.Core.Helpers;
    using CS330_MigratedScene.Code.Graphics;
    using UnityEngine;

    public class MusicBoxBuilder
    {
        /// <summary>
        /// Constructs the music box object using the cube primitive.
        /// </summary>
        /// <param name="assetManager">Needed to retrieve necessary materials and textures</param>
        public GameObject BuildMusicBox(AssetManager assetManager)
        {
            GameObject musicBox = new GameObject("MusicBox");

            // Reusable scaling and positioning variables
            float boxHeight = 2f;
            float boxWidth = 3.0f;
            float boxPositionY = boxHeight / 2f;

            // Get materials for box
            Material paintedWoodMaterial = assetManager.GetMaterial("M_PaintedWood");

            // Get materials for decals
            Material hpAlwaysMaterial = assetManager.GetMaterial("M_HPAlways");
            Material hpCrestMaterial = assetManager.GetMaterial("M_HPCrest");

            // Build music box using cube primitive
            GameObject box = MeshBuilder.BuildPrimitiveMesh(PrimitiveType.Cube, paintedWoodMaterial);
            box.name = "Box";

            Vector3 boxScale = new Vector3(boxWidth, boxHeight, boxWidth);
            Vector3 boxPosition = new Vector3(0f, boxPositionY, 0f);

            TransformHelper.SetTransforms(box, boxPosition, boxScale, Quaternion.identity, musicBox.transform);

            // Calculate position of box face and add small offset to prevent Z-fighting with decal images
            float offset = 0.005f;
            // Since the decals are parented to the box, they are using the box's original unscaled values (1, 1, 1)
            // So the half depth needed to accurately calculate the position of the decals is 0.5
            float originalMeshHalfDepth = 0.5f;
            float decalPosition = box.transform.localPosition.z + originalMeshHalfDepth + offset;

            Vector3 decalSize = Vector3.one;

            // Apply decals to appropriate sides of box -- HPAlways goes on the front & back sides
            ApplyDecal(box.transform, hpAlwaysMaterial, Vector3.forward * decalPosition, decalSize);
            ApplyDecal(box.transform, hpAlwaysMaterial, Vector3.back * decalPosition, decalSize);

            // HPCrest goes on left and right sides
            ApplyDecal(box.transform, hpCrestMaterial, Vector3.left * decalPosition, decalSize);
            ApplyDecal(box.transform, hpCrestMaterial, Vector3.right * decalPosition, decalSize);

            return musicBox;
        }

        /// <summary>
        /// Applies a decal to a specified game object at a given local position and scale.
        /// </summary>
        /// <param name="gameObject">The transform of the game object to which the decal will be applied.</param>
        /// <param name="material">The material used for the decal.</param>
        /// <param name="localPosition">The local position where the decal will be placed.</param>
        /// <param name="scale">The scale of the decal.</param>
        private void ApplyDecal(Transform gameObject, Material material, Vector3 localPosition, Vector3 scale)
        {
            GameObject decalObject = MeshBuilder.BuildPrimitiveMesh(PrimitiveType.Quad, material);
            decalObject.name = $"DecalObject_{material.name}";

            // Set position, parent, and rotation
            TransformHelper.SetTransforms(decalObject, localPosition, scale, Quaternion.LookRotation(-localPosition.normalized), gameObject);
        }
    }
}