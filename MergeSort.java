import java.util.Arrays;

public class MergeSort {
    public static void sort(int[] a) {
        int n = a.length;
        for (int w = 1; w < n; w *= 2) {
            for (int li = 0; li < n; li += 2 * w) {
                int mi = Math.min(li + w, n);
                int hi  = Math.min(li + 2 * w, n);
                if (mi < hi && a[mi - 1] <= a[mi]) continue;
                int i = li;
                int j = mi;
                while (i < j && j < hi) {
                    if (a[i] <= a[j]) {
                        i++;
                    } else {
                        int t = a[j];
                        for (int k = j; k > i; k--) a[k] = a[k - 1];
                        a[i] = t;
                        i++;
                        j++;
                    }
                }
            }
        }
    }
}