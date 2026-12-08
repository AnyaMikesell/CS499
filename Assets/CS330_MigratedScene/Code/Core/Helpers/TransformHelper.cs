/*
 * FILE: TransformHelper.cs
 * ---------------------------
 * This file contains the implementation of the TransformHelper class, which is responsible
 * for setting object transformations.
 * 
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS 499 - Computer Science Capstone
 *
 * INITIAL VERSION: November 14, 2026
 * LAST REVISED: November 15, 2026
 * 
 * RESPONSIBILITIES:
 * - Set the local position, scale, and rotation of provided GameObject.
 * - Set the parent Transform for the GameObject.
 */

using UnityEngine;

namespace CS330_MigratedScene.Code.Core.Helpers
{
    public static class TransformHelper
    {
        /// <summary>
        /// Sets the transforms for the GameObject based on the provided parameters.
        /// </summary>
        /// <param name="gameObject">GameObject for which to set the transforms.</param>
        /// <param name="position">Local position of object relative to parent.</param>
        /// <param name="scale">Local scale of object relative to parent.</param>
        /// <param name="rotation">Local rotation of object relative to parent.</param>
        /// <param name="parentObject">Parent Transform which GameObject will be attached to.</param>
        public static void SetTransforms(GameObject gameObject, Vector3 position, Vector3 scale, 
            Quaternion rotation, Transform parentObject = null)
        {
            // Set parent Transform if provided
            if (parentObject != null)
            {
                // Using 'false' preserves the object's local transforms 
                gameObject.transform.SetParent(parentObject, false);
            }

            // Set local position, scale, and rotation
            gameObject.transform.localPosition = position;
            gameObject.transform.localScale = scale;
            gameObject.transform.localRotation = rotation;
        }
    }
}