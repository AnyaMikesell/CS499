/*
 * FILE: WaxSphere.cs
 * ---------------------------
 * This file contains the implementation of the WaxSphere struct, which is responsible
 * for encapsulating and defining the variables for the lava lamp wax spheres.
 * 
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS 499 - Computer Science Capstone
 *
 * INITIAL VERSION: November 20, 2026
 * LAST REVISED: November 23, 2026
 * 
 * RESPONSIBILITIES:
 * - Defines the lava lamp wax sphere variables.
 * - Manages controlled access to lava lamp wax sphere data.
 */

using UnityEngine;

namespace CS330_MigratedScene.Code.Simulations
{
    public struct WaxSphere
    {
        /* 
         * These density values are based on those provided by MATH3510EDENSMITH in: 
         * MATH3510EDENSMITH. (2014, October 7). Fluid Dynamics of a Lava Lamp. 
         * Wordpress. https://math3510edensmith.wordpress.com/2014/10/07/fluid-dynamics-of-a-lava-lamp/
         * Values are estimated based on the idea that added density modifiers are often used in lava lamps.
         */
        public const float ColdWaxDensity = 1015f;        // Units: kg/m^(3)  when sphere.Temperature = 0  1012
        public const float HotWaxDensity = 980f;          // Units: kg/m^(3)  when sphere.Temperature = 1  988
        public const float LiquidViscosity = 0.002f;      // Units: kg/m*s (Pa*s); viscosity of water/glycol mix used in lava lamps.

        public GameObject SphereObject;
        public Vector3 Scale;
        public Vector3 Position;
        public Vector3 Velocity;
        public float Radius;             // largest radius
        public float InitialX;
        public float InitialZ;
        public float Volume;
        public float ColdVolume;         // Units: m^3  volume when wax is cold (Temperature = 0)
        public float HotVolume;          // Units: m^3  volume when wax is fully heated (Temperature = 1)
        public float Mass;               // Units: kg
        public float DragCoefficient;    // Units: kg/s
        public float Temperature;        // Normalized 0-1 range

        public WaxSphere(GameObject sphereObject, Vector3 scale, Vector3 position, float radius)
        {
            this.SphereObject = sphereObject;
            this.Scale = scale;
            this.Position = position;
            this.Radius = radius;

            Velocity = Vector3.zero;

            InitialX = position.x;
            InitialZ = position.z;

            ColdVolume = (4f / 3f) * Mathf.PI * ((scale.x / 2f) * (scale.y / 2f) * (scale.z / 2f));
            Volume = ColdVolume;
            Mass = ColdWaxDensity * ColdVolume;
            HotVolume = Mass / HotWaxDensity;
            
            // Stokes' Law drag force coefficient
            DragCoefficient = 6f * Mathf.PI * LiquidViscosity * (scale.x / 2f);

            Temperature = 0f;
        }

        /// <summary>
        /// Calculates the position for the bottom edge of the sphere.
        /// </summary>
        /// <returns>Float representing bottom edge position of sphere.</returns>
        public readonly float GetBottomY()
        {
            return this.Position.y - (this.Scale.y / 2f);
        }

        /// <summary>
        /// Calculates the position for the top edge of the sphere.
        /// </summary>
        /// <returns>Float representing top edge position of sphere.</returns>
        public readonly float GetTopY()
        {
            return this.Position.y + (this.Scale.y / 2f);
        }

        /// <summary>
        /// Calculates the drag coefficient which is updated frequently during the simulation.
        /// </summary>
        /// <returns>Float representing the updated drag coefficient.</returns>
        public readonly float GetDragCoefficient()
        {
            return (6f * Mathf.PI * LiquidViscosity * (this.Scale.x / 2f));
        }
    }
}