/*
 * FILE: LiveDataTestUtil.java
 *
 * PURPOSE: This file implements the LiveDataTestUtil class, which is responsible
 * for testing the functionality of the LiveData.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Computer Science Capstone
 * ORIGINAL COURSE: CS360 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 12/03/2026
 * LAST REVISED: 12/04/2026
 *
 * RESPONSIBILITIES:
 * - Test the functionality of the LiveData.
 * - Provide utility methods for testing LiveData.
 */

package cs360.inventoryapp.database;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeoutException;

public class LiveDataTestUtil {
    // Utility method for testing LiveData
    @SuppressWarnings("unchecked")
    public static <T> T getOrAwaitValue(final LiveData<T> liveData)
            throws InterruptedException, TimeoutException {
        final Object[] data = new Object[1];
        final CountDownLatch latch = new CountDownLatch(1);

        // Observe the returned LiveData
        Observer<T> observer = new Observer<T>() {
            @Override
            public void onChanged(@Nullable T o) {
                data[0] = o;
                latch.countDown();
                liveData.removeObserver(this);
            }
        };
        liveData.observeForever(observer);
        if (!latch.await(2, java.util.concurrent.TimeUnit.SECONDS)) {
            liveData.removeObserver(observer);
            throw new TimeoutException("LiveData value was never set.");
        }
        return (T) data[0];
    }
}
