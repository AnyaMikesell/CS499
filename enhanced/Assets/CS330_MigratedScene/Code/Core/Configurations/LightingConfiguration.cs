/*
 * FILE: LightingConfiguration.cs
 * ---------------------------
 * This file contains the implementation of the LightingConfiguration class, which is responsible
 * for maintaining the lighting configuration values.
 * 
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS 499 - Computer Science Capstone
 *
 * INITIAL VERSION: December 01, 2026
 * LAST REVISED: December 10, 2026
 * 
 * RESPONSIBILITIES:
 * - Stores values for creating scene lights.
 * - Maintains intensity and range values for directional and point lights.
 */

namespace CS330_MigratedScene.Code.Core.Configurations
{
    public static class LightingConfiguration
    {
        // Directional light intensity values range from 0.0-2.0, Unity default is 1.0.
        public const float LowDirectionalIntensity = 0.05f;
        public const float DefaultDirectionalIntensity = 1.0f;
        public const float MaxDirectionalIntensity = 2.0f;

        // Point light intensity values range
        public const float DefaultPointIntensity = 1.0f;
        public const float LampPointIntensity = 18.0f;
        public const float LowPointIntensity = 20.0f;
        public const float MidPointIntensity = 35.0f;
        public const float MaxPointIntensity = 150.0f;

        // Point light range values 
        // Unity's default range is 10, but this is too small for the current/original scene scale.
        public const float LowPointRange = 5.0f;
        public const float DefaultPointRange = 10.0f;
        public const float MidPointRange = 20.0f;
        public const float MaxPointRange = 50.0f;
    }
}
