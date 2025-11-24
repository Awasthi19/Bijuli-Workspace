# [OPTIMIZATION-1]  N+1 query pattern

Identified and resolved severe N+1 query pattern affecting 800+ customer records; consolidated queries to batch-load related data, decreasing total DB calls from 4000+ to 5 and improving performance by ~85%.