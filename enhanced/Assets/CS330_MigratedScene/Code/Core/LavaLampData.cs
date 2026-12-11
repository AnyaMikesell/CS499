/*
 * FILE: LavaLampData.cs
 * ---------------------------
 * This file contains the implementation of the LavaLampData class, which is responsible
 * for managing the data values associated with the LavaLamp glass cylinder object.
 * 
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS 499 - Computer Science Capstone
 *
 * INITIAL VERSION: November 22, 2026
 * LAST REVISED: November 23, 2026
 * 
 * RESPONSIBILITIES:
 * - Manages the shared data for the lava lamp glass cylinder.
 * - Provides secure access to shared lava lamp glass cylinder data.
 * - Manages the collection of lava lamp WaxSphere objects.
 * - Enables centralized access to shared data, reducing redundancies.
 */

using UnityEngine;
using System.Collections.Generic;

namespace CS330_MigratedScene.Code.Core
{
    using CS330_MigratedScene.Code.Core.Helpers;
    using CS330_MigratedScene.Code.Simulations;

    public class LavaLampData
    {
        // Public properties: all files can read these values but they can only be set once
        // Prevents accidental re-assignment of variable values
        public GameObject GlassCylinder { get; }
        public Vector3 GlassCylinderLocalPosition { get; }
        public Vector3 ScaledGlassCylinderSize { get; }
        public float GlassCylinderTop { get; }
        public float GlassCylinderBottom { get; }
        public float TaperedCylinderRatio { get; }
        public float MinSphereRadius { get; }
        public float MaxSphereRadius { get; }
        public float MaxMergeRadius { get; }
        public List<WaxSphere> WaxSpheresList { get; }

        /// <summary>
        /// Constructor.
        /// </summary>
        /// <param name="glassCylinder">The lava lamp tapered glass cylinder GameObject.</param>
        /// <param name="glassCylinderLocalPosition">The local position of the tapered glass cylinder.</param>
        /// <param name="mesh">The mesh used for the glass cylinder.</param>
        public LavaLampData(GameObject glassCylinder, Vector3 glassCylinderLocalPosition, Mesh mesh)
        {
            // Set explicitly provided variables
            this.GlassCylinder = glassCylinder;
            this.GlassCylinderLocalPosition = glassCylinderLocalPosition;

            // Calculate the appropriate data to store in the remaining class members
            ScaledGlassCylinderSize = MeshHelper.CalculateScaledMeshSize(GlassCylinder);
            (GlassCylinderTop, GlassCylinderBottom) = MeshHelper.CalculateScaledMeshVerticalBounds(glassCylinderLocalPosition, ScaledGlassCylinderSize.y);
            TaperedCylinderRatio = TaperedCylinderHelper.CalculateTaperedCylinderRatio(mesh);

            // Calculate the minimum and maximum sphere sizes possible for the scaled mesh
            // Radius at smallest point (top of tapered cylinder)
            float minCylinderRadius =TaperedCylinderHelper.CalculateCylinderRadiusAtTargetHeight(
                GlassCylinderTop, 
                ScaledGlassCylinderSize, 
                GlassCylinderBottom, 
                TaperedCylinderRatio);

            // Allow for smaller spheres (1/8 diameter), but no smaller than 0.15f
            MinSphereRadius = Mathf.Max(0.15f, minCylinderRadius / 4f);

            // Maximum sphere radius must not exceed the cylinder radius when rising to the top
            float maxCylinderRadius = Mathf.Max(0f, TaperedCylinderHelper.CalculateCylinderRadiusAtTargetHeight(
                GlassCylinderBottom, 
                ScaledGlassCylinderSize, 
                GlassCylinderBottom, 
                TaperedCylinderRatio));

            MaxSphereRadius = Mathf.Max(0f, (maxCylinderRadius - (minCylinderRadius / 2f)));

            // Spheres can only fit up to 90% of the smallest part of the cylinder
            MaxMergeRadius = (minCylinderRadius * 0.95f);

            // Intialize WaxSpheres list
            WaxSpheresList = new List<WaxSphere>();
        }

        /// <summary>
        /// Calculates the height corresponding to a specified percentage of the lava lamp's glass cylinder.
        /// </summary>
        /// <param name="percentOfCylinder">The percentage of the cylinder's height, expressed as a float.</param>
        /// <returns>The height of the glass cylinder at the given percentage.</returns>
        public float GetHeightFromPercentage(float percentOfCylinder)
        {
            return GlassCylinderBottom + (ScaledGlassCylinderSize.y * percentOfCylinder);
        }
    }
}