/*
 * FILE: SimulationPerformanceTests.cs
 * ---------------------------
 * This file contains the implementation of the SimulationPerformanceTests class, which is responsible
 * for testing the performance of the WaxSphereSimulation in the lava lamp scene. It measures the time 
 * complexity of the simulation based on the number of wax spheres and whether merging behavior is enabled.
 * 
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS 499 - Computer Science Capstone
 *
 * INITIAL VERSION: December 09, 2026
 * LAST REVISED: December 09, 2026
 * 
 * RESPONSIBILITIES:
 * - Constructs and runs performance tests for the WaxSphereSimulation.
 */

using NUnit.Framework;
using System.Collections;
using System.Text;
using UnityEngine;
using UnityEngine.TestTools;

using CS330_MigratedScene.Code.Core;
using CS330_MigratedScene.Code.Simulations;
using CS330_MigratedScene.Code.Graphics;
using CS330_MigratedScene.Code.Generation.Builders;
using CS330_MigratedScene.Code.Generation;
using System.Diagnostics;
using System.Collections.Generic;
using System.Linq;

public class SimulationPerformanceTests
{
    /// <summary>
    /// Represents the outcome of a simulation performance test, including sphere count, merging status, number of
    /// tests, pairwise checks, and average step time in milliseconds.
    /// </summary>
    private struct TestResult
    {
        public int SphereCount;
        public bool MergingEnabled;
        public int Tests;
        public int PairwiseChecks;
        public double AverageStepTimeMs;
    }

    private AssetManager m_assetManager;
    private List<TestResult> m_testResults;

    /// <summary>
    /// Initializes the asset manager and prepares the test results list for the test suite.
    /// </summary>
    [OneTimeSetUp]
    public void OneTimeSetUp()
    {
        m_assetManager = new AssetManager();

        // Initialize the test results list
        m_testResults = new List<TestResult>();
    }

    /// <summary>
    /// Records simulation performance by measuring time complexity based on the number of wax spheres and merging
    /// behavior.
    /// [Values(...)] = NUnit attribute that specifies the different values to test for the parameters.
    /// </summary>
    /// <param name="sphereCount">Number of wax spheres to generate for the simulation.</param>
    /// <param name="mergingEnabled">Specifies whether merging behavior is enabled during the simulation.</param>
    /// <returns>An enumerator for the coroutine that records the simulation.</returns>
    [UnityTest]
    public IEnumerator RecordSimulationTimeComplexity(
        [Values(5, 10, 15, 30, 60, 100, 200)] int sphereCount,
        [Values(true, false)] bool mergingEnabled)
    {
        // Number of tests to run for each configuration to get an average time complexity
        int tests = 5;
        int stabilizeSteps = 50;
        int simulationSteps = 1000;
        List<double> testAverageStepTimeMs = new List<double>(tests);

        for (int i = 0; i < tests; i++)
        {
            // Build lava lamp GameObject
            LavaLampBuilder builder = new LavaLampBuilder();
            GameObject lavaLamp = builder.BuildLavaLamp(m_assetManager);

            // Get the Simulation component
            Transform waxSphereRoot = lavaLamp.transform.Find("WaxSphereRoot");

            // Validate that the WaxSphereRoot and WaxSphereSimulation components exist
            Assert.IsNotNull(waxSphereRoot, "WaxSphereRoot not found in LavaLamp GameObject.");
            // Use TryGetComponent to avoid exceptions if the component is not found
            Assert.IsTrue(waxSphereRoot.TryGetComponent(out WaxSphereSimulation simulation), "WaxSphereSimulation component was not found.");

            // Get the LavaLampData component
            LavaLampData lampData = simulation.GetLampData();

            // Destroy any existing WaxSphere GameObjects in the WaxSphere list to ensure a clean slate for the test
            foreach (WaxSphere sphere in lampData.WaxSpheresList)
            {
                Object.Destroy(sphere.SphereObject);
            }

            // Clear the WaxSpheresList to remove references to destroyed spheres
            lampData.WaxSpheresList.Clear();

            // Generate test count
            WaxSphereGenerator generator = new WaxSphereGenerator();
            generator.GenerateWaxSpheres(lampData, waxSphereRoot, m_assetManager.GetMaterial("M_Wax"), sphereCount);

            // Initialize the simulation with the lamp data
            simulation.Initialize(lampData);

            // Configure merging behavior (default behavior sets merging to false)
            if (mergingEnabled)
            {
                simulation.ToggleMerging();
            }

            // Give Unity time to finish destroying old GameObjects
            yield return null;

            // Allow 50 frames for the simulation to stabilize before timing
            for (int j = 0; j < stabilizeSteps; j++)
            {
                simulation.StepSimulation();
            }

            // Measure the time taken for 1000 simulation steps
            Stopwatch stopwatch = Stopwatch.StartNew();

            for (int j = 0; j < simulationSteps; j++)
            {
                simulation.StepSimulation();
            }

            stopwatch.Stop();

            // Calculate average time per step for this test
            testAverageStepTimeMs.Add(stopwatch.Elapsed.TotalMilliseconds / simulationSteps);

            // Clean up the lava lamp GameObject after the test
            Object.Destroy(lavaLamp);
            // Give Unity time to finish destroying the GameObject
            yield return null;
        }

        // Calculate the pairwise checks and average per step time for the current test configuration
        int pairwiseChecks = (sphereCount * (sphereCount - 1)) / 2;
        double meanTimeMs = testAverageStepTimeMs.Average();

        // Store the test result for reporting later
        m_testResults.Add(new TestResult
        {
            SphereCount = sphereCount,
            MergingEnabled = mergingEnabled,
            Tests = tests,
            PairwiseChecks = pairwiseChecks,
            AverageStepTimeMs = meanTimeMs
        });
    }

    /// <summary>
    /// Outputs the simulation time complexity report to the console after all tests have run.
    /// </summary>
    [OneTimeTearDown]
    public void OneTimeTearDown()
    {
        // Prepare the test report in CSV format
        StringBuilder m_testReport = new StringBuilder();
        // Define column names
        m_testReport.AppendLine("Number of Spheres,Merging Enabled,Total Pairwise Checks Possible,Average Time Per Step (ms)," +
            "Theoretical Asymptotic Growth Ratio,Theoretical Exact Operation Growth Ratio,Measured Growth Ratio");

        // Group the test results by sphere count and merging status for better organization in the report
        // Sorts in ascending order according to sphere count
        // Uses LINQ query syntax
        List<TestResult> sortedResults =
            (from results in m_testResults
            orderby results.MergingEnabled, results.SphereCount ascending
            select results
            ).ToList();

        for (int i = 0; i < sortedResults.Count; i++)
        {
            TestResult currentResult = sortedResults[i];
            double asymptoticTheoreticalScalingFactor = 1.0;
            double exactOperationTheoreticalScalingFactor = 1.0;
            double measuredScalingFactor = 1.0;

            // Compare against previous result with the same merging status to calculate scaling factors
            if (i > 0 && sortedResults[i - 1].MergingEnabled == currentResult.MergingEnabled)
            {
                TestResult previousResult = sortedResults[i - 1];
                // Calculate the asymptotic theoretical scaling factor based on the ratio of sphere counts
                double ratio = (double)currentResult.SphereCount / previousResult.SphereCount;
                asymptoticTheoreticalScalingFactor = ratio * ratio;

                exactOperationTheoreticalScalingFactor = (double)currentResult.PairwiseChecks / previousResult.PairwiseChecks;

                measuredScalingFactor = currentResult.AverageStepTimeMs / previousResult.AverageStepTimeMs;
            }

            // Append the test result to the report
            m_testReport.AppendLine($"{currentResult.SphereCount}," +
                $"{currentResult.MergingEnabled}," +
                $"{currentResult.PairwiseChecks}," +
                $"{currentResult.AverageStepTimeMs:F5}," +
                $"{asymptoticTheoreticalScalingFactor:F3}," +
                $"{exactOperationTheoreticalScalingFactor:F3}," +
                $"{measuredScalingFactor:F3}");
        }

        // Output the test report to the console
        UnityEngine.Debug.Log("Simulation Performance Report (CSV)\n" + m_testReport.ToString());
    }
}
