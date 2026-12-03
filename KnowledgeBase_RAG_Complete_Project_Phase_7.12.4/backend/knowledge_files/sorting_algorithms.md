# Sorting Algorithms

**Source**: *Introduction to Algorithms* (CLRS, 4th ed.), Ch. 2-4, 8; CP-Algorithms: https://cp-algorithms.com/algorithms/  
**Official URL**: https://cp-algorithms.com/algorithms/  
**Applicable Version**: CLRS 4th edition (2022); CP-Algorithms accessed 2026-11-25  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Data Structures and Algorithms

## Definition and Purpose

Sorting rearranges a sequence of elements into non-decreasing (or non-increasing) order. It is a fundamental building block for searching, deduplication, data processing, and many other algorithms. Sorting algorithms are classified by: time complexity, space complexity, stability, and adaptivity.

## Core Algorithms

### Comparison-Based Sorts

**Bubble Sort**: Repeatedly swap adjacent out-of-order elements. O(n²) worst/average; O(n) best (already sorted). Stable. In-place.

**Selection Sort**: Repeatedly find minimum and swap to front. O(n²) always. Not stable. In-place.

**Insertion Sort**: Build sorted prefix by inserting each element into its correct position. O(n²) worst/average; O(n) best (nearly sorted). Stable. In-place. Optimal for small n or nearly sorted data.

**Merge Sort**: Divide-and-conquer. Split array in half, recursively sort, merge sorted halves. O(n log n) worst/average/best. Stable. O(n) auxiliary space. Not in-place (standard).

```python
def merge_sort(arr):
    if len(arr) <= 1:
        return arr
    mid = len(arr) // 2
    left = merge_sort(arr[:mid])
    right = merge_sort(arr[mid:])
    return merge(left, right)

def merge(left, right):
    result = []
    i = j = 0
    while i < len(left) and j < len(right):
        if left[i] <= right[j]:
            result.append(left[i]); i += 1
        else:
            result.append(right[j]); j += 1
    result.extend(left[i:]); result.extend(right[j:])
    return result
```

**Quick Sort**: Divide-and-conquer. Pick pivot, partition around pivot, recurse on partitions. O(n log n) average; O(n²) worst (bad pivots). Not stable. In-place (with O(log n) stack).

```python
def quick_sort(arr, low=0, high=None):
    if high is None: high = len(arr) - 1
    if low < high:
        p = partition(arr, low, high)
        quick_sort(arr, low, p - 1)
        quick_sort(arr, p + 1, high)

def partition(arr, low, high):
    pivot = arr[high]
    i = low - 1
    for j in range(low, high):
        if arr[j] <= pivot:
            i += 1
            arr[i], arr[j] = arr[j], arr[i]
    arr[i + 1], arr[high] = arr[high], arr[i + 1]
    return i + 1
```

**Heap Sort**: Build max-heap, repeatedly extract max to end of array. O(n log n) worst/average/best. Not stable. In-place.

```python
def heap_sort(arr):
    # Build max-heap
    n = len(arr)
    for i in range(n // 2 - 1, -1, -1):
        heapify(arr, n, i)
    # Extract elements
    for i in range(n - 1, 0, -1):
        arr[0], arr[i] = arr[i], arr[0]
        heapify(arr, i, 0)

def heapify(arr, n, i):
    largest = i
    left = 2 * i + 1
    right = 2 * i + 2
    if left < n and arr[left] > arr[largest]: largest = left
    if right < n and arr[right] > arr[largest]: largest = right
    if largest != i:
        arr[i], arr[largest] = arr[largest], arr[i]
        heapify(arr, n, largest)
```

### Non-Comparison Sorts (Linear Time)

**Counting Sort**: For integers in range [0, k]. Count frequencies, compute cumulative counts, place elements. O(n + k) time, O(n + k) space. Stable.

**Radix Sort**: Sort by digit (LSD or MSD) using counting sort as subroutine. O(d(n + b)) where d = digits, b = base. Stable. For fixed-width integers (e.g., 32-bit), O(n).

**Bucket Sort**: Distribute elements into buckets, sort each bucket, concatenate. O(n + k) average when input uniformly distributed.

## Time/Space Complexity Summary

| Algorithm | Best | Average | Worst | Space | Stable | In-Place |
|-----------|------|---------|-------|-------|--------|----------|
| Bubble Sort | O(n) | O(n²) | O(n²) | O(1) | Yes | Yes |
| Selection Sort | O(n²) | O(n²) | O(n²) | O(1) | No | Yes |
| Insertion Sort | O(n) | O(n²) | O(n²) | O(1) | Yes | Yes |
| Merge Sort | O(n log n) | O(n log n) | O(n log n) | O(n) | Yes | No* |
| Quick Sort | O(n log n) | O(n log n) | O(n²) | O(log n) | No | Yes |
| Heap Sort | O(n log n) | O(n log n) | O(n log n) | O(1) | No | Yes |
| Counting Sort | O(n + k) | O(n + k) | O(n + k) | O(n + k) | Yes | No |
| Radix Sort | O(d(n+b)) | O(d(n+b)) | O(d(n+b)) | O(n+b) | Yes | No |
| Timsort (Python/Java) | O(n) | O(n log n) | O(n log n) | O(n) | Yes | No |

*In-place merge sort exists but complex and slower.

## Advantages, Limitations, Trade-offs

| Algorithm | When to Use |
|-----------|-------------|
| **Insertion Sort** | Small n (< 50), nearly sorted, online/streaming |
| **Merge Sort** | Stable sort required, linked lists, external sorting |
| **Quick Sort** | General-purpose in-memory sorting (with good pivot) |
| **Heap Sort** | Guaranteed O(n log n), memory-constrained |
| **Timsort** | Real-world data with runs (Python, Java, Rust) |
| **Counting/Radix** | Integer keys with small range |
| **Bucket Sort** | Uniformly distributed floating-point |

## Common Edge Cases

- **Empty array**: Return immediately
- **Single element**: Already sorted
- **All equal elements**: Stable sorts preserve order; quick sort can degrade (use 3-way partition)
- **Already sorted**: Insertion sort O(n); quick sort O(n²) without randomization
- **Reverse sorted**: Insertion sort O(n²); merge/heap O(n log n)
- **Large objects**: Sort indices/pointers, not objects (reduce swap cost)

## Pseudocode Examples

### Quick Sort with Randomized Pivot

```
RANDOMIZED_QUICKSORT(A, low, high):
    if low < high:
        pivot_idx = RANDOM(low, high)
        swap A[pivot_idx] with A[high]
        p = PARTITION(A, low, high)
        RANDOMIZED_QUICKSORT(A, low, p - 1)
        RANDOMIZED_QUICKSORT(A, p + 1, high)
```

### 3-Way Partition Quick Sort (Dutch National Flag)

```
PARTITION_3WAY(A, low, high):
    pivot = A[low]
    lt = low; gt = high; i = low + 1
    while i <= gt:
        if A[i] < pivot:
            swap A[lt], A[i]; lt += 1; i += 1
        elif A[i] > pivot:
            swap A[i], A[gt]; gt -= 1
        else:
            i += 1
    return (lt, gt)  // elements in [lt, gt] equal pivot
```

### External Merge Sort (Files Larger Than Memory)

```
EXTERNAL_MERGE_SORT(input_file, output_file, memory_limit):
    // Phase 1: Create sorted runs
    runs = []
    while not EOF(input_file):
        chunk = read_chunk(input_file, memory_limit)
        sort(chunk)  // in-memory sort
        runs.append(write_temp_file(chunk))
    
    // Phase 2: K-way merge
    K = len(runs)
    while K > 1:
        merge K runs in groups of merge_degree
        write merged runs to new temp files
        K = ceil(K / merge_degree)
    
    move final run to output_file
```

## Practical Use Cases

- **Python sorted()/list.sort()**: Timsort (adaptive, stable, O(n) best)
- **Java Arrays.sort()**: Dual-pivot quicksort (primitives), Timsort (objects)
- **C++ std::sort**: Introsort (quick → heap → insertion)
- **Database ORDER BY**: External merge sort (disk-based)
- **MapReduce**: Distributed sort via partitioning
- **GPU sorting**: Radix sort (high parallelism)

## Source References

1. Cormen, Leiserson, Rivest, Stein — *Introduction to Algorithms*, 4th ed., MIT Press, 2022, Ch. 2-4, 8
2. CP-Algorithms — Sorting: https://cp-algorithms.com/algorithms/ (accessed 2026-11-25)
3. Timsort description: https://github.com/python/cpython/blob/main/Objects/listsort.txt
