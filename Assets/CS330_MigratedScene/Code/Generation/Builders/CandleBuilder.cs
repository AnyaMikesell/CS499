/*
 * FILE: CandleBuilder.cs
 * ---------------------------
 * This file contains the implementation of the CandleBuilder class, which is responsible
 * for building the ceramic candle scene object.
 * 
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS 499 - Computer Science Capstone
 *
 * INITIAL VERSION: November 13, 2026
 * LAST REVISED: November 14, 2026
 * 
 * RESPONSIBILITIES:
 * - Constructs the ceramic candle object using primitive shapes.
 * - Applies appropriate transformations and materials to the candle object.
 */

using UnityEngine;

namespace CS330_MigratedScene.Code.Generation.Builders
{
    using CS330_MigratedScene.Code.Core.Helpers;
    using CS330_MigratedScene.Code.Graphics;

    public class CandleBuilder
    {
        /// <summary>
        /// Constructs a candle object using the primitive cylinder and cube shapes.
        /// </summary>
        /// <param name="assetManager"></param>
        /// <returns>Candle as a GameObject</returns>
        public GameObject BuildCandle(AssetManager assetManager)
        {
            // Empty root object for candle
            GameObject candle = new GameObject("Candle");
            candle.transform.localPosition = Vector3.zero;
            candle.transform.localScale = Vector3.one;

            // Get candle materials
            Material matteCeramicMaterial = assetManager.GetMaterial("M_BlackCeramic");
            Material leatherMaterial = assetManager.GetMaterial("M_Leather");
            Material matteWoodMaterial = assetManager.GetMaterial("M_MatteWood");

            float candleRadius = 4f;
            float candleHeight = candleRadius / 2f;
            // Cylinder pivot is at the top, not at the center
            float candlePositionY = candleHeight;

            float lidHeight = 0.1f;
            float lidPositionY = candlePositionY + candleHeight + lidHeight;

            float strapWidth = 1f;         // X value
            float strapHeight = 1.25f;     // Y value
            float strapLength = 0.1f;      // Z value
            // Strap needs to sit into candle lid a little so it looks attached when tilted
            float strapPositionY = lidPositionY + (lidHeight / 2f) + (strapHeight / 3f);
            // Strap needs to be tilted backwards towards the wall
            float strapTilt = 45f;
            Quaternion strapRotation = Quaternion.Euler(strapTilt, 0.0f, 0.0f);

            float origin = 0.0f;
            float onePointOneScale = 1.1f;

            /* 
             * Build ceramic candle body using cylinder 
             */

            GameObject candleBody = MeshBuilder.BuildPrimitiveMesh(PrimitiveType.Cylinder, matteCeramicMaterial);
            candleBody.name = "CandleBody";

            // Set position and scale
            Vector3 candleBodyPosition = new Vector3(origin, candlePositionY, origin);
            Vector3 candleBodyScale = new Vector3(candleRadius, candleHeight, candleRadius);

            TransformHelper.SetTransforms(candleBody, candleBodyPosition, candleBodyScale, Quaternion.identity, candle.transform);

            /* 
             * Build candle lid using flattened cylinder
             */
            GameObject candleLid = MeshBuilder.BuildPrimitiveMesh(PrimitiveType.Cylinder, matteWoodMaterial);
            candleLid.name = "CandleLid";

            // Set position and scale
            Vector3 candleLidPosition = new Vector3(origin, lidPositionY, origin);
            Vector3 candleLidScale = new Vector3(candleRadius, lidHeight, candleRadius);

            TransformHelper.SetTransforms(candleLid, candleLidPosition, candleLidScale, Quaternion.identity, candle.transform);

            /* 
             * Build leather lid strap 
             */

            GameObject leatherStrap = MeshBuilder.BuildPrimitiveMesh(PrimitiveType.Cube, leatherMaterial);
            leatherStrap.name = "leatherStrap";

            // Set position and scale
            Vector3 leatherStrapPosition = new Vector3(origin, strapPositionY, origin);
            Vector3 leatherStrapScale = new Vector3(strapWidth, strapHeight, strapLength);

            TransformHelper.SetTransforms(leatherStrap, leatherStrapPosition, leatherStrapScale, strapRotation, candle.transform);

            // Calculate the Z-axis offset occurring from tilting the strap so it can be re-centered on the candle lid
            float offsetZ = (strapHeight / 3f) * Mathf.Sin(Mathf.Deg2Rad * strapTilt);

            Vector3 newLeatherStrapPosition = new Vector3(origin, strapPositionY, offsetZ);

            leatherStrap.transform.localPosition = newLeatherStrapPosition;

            // Increase scale to better match original scene
            candle.transform.localScale = new Vector3(onePointOneScale, onePointOneScale, onePointOneScale);

            return candle;
        }
    }
}
