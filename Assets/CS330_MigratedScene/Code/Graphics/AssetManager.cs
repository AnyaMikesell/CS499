/*
 * FILE: AssetManager.cs
 * ---------------------------
 * This file contains the implementation of the AssetManager class, which is a generic 
 * class responsible for managing the graphical assets used in the scene. 
 * 
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS 499 - Computer Science Capstone
 *
 * INITIAL VERSION: November 13, 2026
 * LAST REVISED: November 15, 2026
 * 
 * RESPONSIBILITIES:
 * - Load graphics assets into memory from the specified Resources sub-folder.
 * - Intended to load Materials and custom shape Meshes into memory.
 * - Manage graphics assets.
 * - Provide secure access to graphics assets.
 */

using System;
using System.Collections.Generic;
using UnityEngine;

namespace CS330_MigratedScene.Code.Graphics
{
    public class AssetManager
    {
        // Store materials with case-insensitive keys
        // Readonly prevents reassignment of dictionary
        private readonly Dictionary<string, Material> m_materials = new Dictionary<string, Material>(StringComparer.OrdinalIgnoreCase);

        // Dictionary for custom shape meshes
        private readonly Dictionary<string, Mesh> m_meshes = new Dictionary<string, Mesh>(StringComparer.OrdinalIgnoreCase);

        // Dictionary for decal texture images
        private readonly Dictionary<string, Texture2D> m_decals = new Dictionary<string, Texture2D>(StringComparer.OrdinalIgnoreCase);

        /// <summary>
        /// Loads in Materials and custom Meshes upon class instantiation
        /// </summary>
        public AssetManager()
        {
            // Load materials
            LoadAssets("Materials", m_materials);

            // Load meshes
            LoadAssets("Meshes", m_meshes);

            // Load decals
            LoadAssets("Decals", m_decals);
        }

        /// <summary>
        /// Generic method loads assets into memory.
        /// Uses C# constraint to restrict accepted parameters to Unity Object types.
        /// </summary>
        /// <param name="resourceFolder">The Resource sub-folder in which the assets are stored.</param>
        /// <param name="dictionary">The dictionary within which the assets will be stored.</param>
        public void LoadAssets<T>(string resourceFolder, Dictionary<string, T> dictionary) where T : UnityEngine.Object
        {
            // Verify provided resourceFolder exists; is not null/empty
            if (string.IsNullOrEmpty(resourceFolder))
            {
                Debug.LogError("Resource folder path is null or empty. Please provide a valid path.");
                return;
            }

            // Load assets from the specified Resources folder
            T[] loadedAssets = Resources.LoadAll<T>(resourceFolder);

            // Verify that assets were loaded properly; otherwise, notify and exit method
            if (loadedAssets.Length == 0)
            {
                Debug.LogWarning($"No assets found in Resources/'{resourceFolder}'.");
                return;
            }

            // Populate dictionary with loaded assets
            foreach (T asset in loadedAssets)
            {
                // Unity automatically sets Mesh object names to readable values with spaces
                // These names do not match file names, so spaces are stripped to improve code consistency
                // And enable easier lookups
                string strippedName = asset.name.Replace(" ", "");
                string assetName = strippedName;

                // Needed to catch and handle potential name duplicates to prevent overwriting existing assets
                int duplicateCount = 1;

                // Check for potential duplicate assets in dictionary
                // To prevent overwriting existing assets, alter the asset name if a duplicate exists
                while (dictionary.ContainsKey(assetName))
                {
                    assetName = $"duplicate{duplicateCount}_{strippedName}";
                    duplicateCount++;
                }

                // Check if asset already exists to alert if new asset name will be altered
                if (!string.Equals(assetName, strippedName, StringComparison.Ordinal))
                {
                    Debug.LogWarning($"Duplicate asset key: '{strippedName}' already exists in '{resourceFolder}' dictionary. " +
                        $"New asset stored as: '{assetName}'.");
                }

                // Dictionary key = assetName, dictionary value = asset object
                dictionary[assetName] = asset;
            }
        }

        /// <summary>
        /// Accessor method for retrieving an asset by name.
        /// Again uses C# constraint to restrict acceptable types to Unity Objects
        /// </summary>
        /// <param name="assetName">The name of the asset being retrieved.</param>
        /// <param name="dictionary">The dictionary from which to retrieve the asset.</param>
        /// <returns>Asset if it exists; otherwise, null</returns>
        private T GetAsset<T>(string assetName, Dictionary<string, T> dictionary) where T : UnityEngine.Object
        {
            // Verify that assetName is not null
            if (string.IsNullOrEmpty(assetName))
            {
                Debug.LogWarning($"Asset name is null or empty. Please provide a valid name.");
                return null;
            }

            // If it exists, securely retrieve the asset from dictionary using TryGetValue to avoid KeyNotFoundException
            if (dictionary.TryGetValue(assetName, out T asset))
            {
                return asset;
            }

            Debug.LogWarning($"Asset '{assetName}' not found in AssetManager.");
            return null;
        }

        /// <summary>
        /// Public method to retrieve specified Mesh; calls generic GetAsset method
        /// </summary>
        /// <param name="meshName">The name of the mesh object to retrieve.</param>
        /// <returns>Mesh if it exists; otherwise, null (based on return value of GetAsset)</returns>
        public Mesh GetMesh(string meshName)
        {
            Mesh mesh = GetAsset(meshName, m_meshes);

            return mesh;
        }

        /// <summary>
        /// Public method to retrieve specified Material; calls generic GetAsset method
        /// </summary>
        /// <param name="materialName">The name of the material object to retrieve.</param>
        /// <returns>Material if it exists; otherwise, null (based on return value of GetAsset)</returns>
        public Material GetMaterial(string materialName)
        {
            Material material = GetAsset(materialName, m_materials);

            return material;
        }

        /// <summary>
        /// Retrieves the texture image associated with the specified decal name.
        /// </summary>
        /// <param name="decalName">The name of the decal to retrieve.</param>
        /// <returns>The texture image corresponding to the decal name.</returns>
        public Texture2D GetDecal(string decalName)
        {
            Texture2D decal = GetAsset(decalName, m_decals);

            return decal;
        }
    }
}
