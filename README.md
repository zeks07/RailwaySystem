## Railway System

### Problem:
A railway system consists of several stations connected by one-way tracks.

Each station unloads a type of cargo from a train when it arrives and loads it before it departs.

Trains start from the same initial station and can follow any path.

For each station, we should determine which cargo types might be on a train when it arrives.

### Solution:

After the stations and tracks have been built, we try to upgrade each station for better performance. We do that by 
first adding all stations to our list of railway elements considered for potential upgrades. For easier transfer of 
cargo, we build a track merge junction before the station entrance. If the station was upgraded, we add the new merge
junction and all stations connected to it to the list of potential upgrades. 

With each upgrade check we also check if the potential incoming cargo types have changed, and if so, we add all nodes
connected to that railway system element to the list of potential upgrades. Therefore, iteraltively checking for changes
of incoming cargo types for each element.

In the end, we simply inquire all stations to return the incoming cargo types.

### Technical details:

The solution implements Sea of Nodes technique. [Stations](src/main/kotlin/railway/node/Station.kt) are data nodes 
that act like operators. We cannot, however, merge stations if we detect simple chains, as it is important to us to
know incoming cargo types for each station. So to implement some idealization strategy, I introduced
[Rail Merge Junctions](src/main/kotlin/railway/node/RailMergeJunction.kt). Their job is to make Stations' transfer work 
easier by delegating the merge of incoming cargo types to themselves. [Depot](src/main/kotlin/railway/node/Depot.kt) 
node here is a helping node that acts as a Start Node in SoN. It sets cargo types of trains (in this case to empty), 
and it connects to only one station.

There are no flow control nodes, as each station uses all defined stations in the valid path from the origin. Had the 
railway system had, for example, dispatching depending on cargo types, then it would make sense to also introduce 
flow control.

[Cargo](src/main/kotlin/railway/node/RailMergeJunction.kt) maps to types in SoN. The lattice is simple, consisting only 
of No Trains as Bottom, Any Train as Top, and all possible combinations of cargo types in the middle. 

The [RailwayNetwork](src/main/kotlin/railway/RailwayNetwork.kt) acts as the iterative peephole optimizer.

### Example:

The [example](src/test/resources/RailwayNetwork.txt) shows a railway system with 15 stations and 6 cargo types.

The 15th station is assigned a depot. As it's the only station that is outside a loop, it should not expect any cargo.

On the other hand, stations 13 and 14 are also outside loops, but they are only connected to the railway system by 
outgoing tracks. That means they should not expect any trains to arrive.

The result is shown here:
```
Station <id> (<unload> -> <load>) can expect <cargo type>
Station 1 (3 -> 1) can expect {3, 4, 6, 1}
Station 2 (4 -> 2) can expect {4, 6, 1}
Station 3 (4 -> 3) can expect {6, 1, 2, 3}
Station 4 (2 -> 4) can expect {6, 1, 2, 3}
Station 5 (2 -> 5) can expect {6, 1, 2}
Station 6 (5 -> 6) can expect {6, 1, 5, 4}
Station 7 (1 -> 1) can expect {6, 1, 4}
Station 8 (6 -> 2) can expect {6, 1, 2, 3, 4}
Station 9 (4 -> 3) can expect {1, 2, 3, 4}
Station 10 (1 -> 4) can expect {6, 1, 5, 4}
Station 11 (3 -> 5) can expect {6, 5, 4, 3}
Station 12 (5 -> 6) can expect {6, 5, 4}
Station 13 (14 -> 13) can expect No Train
Station 14 (1 -> 14) can expect No Train
Station 15 (1 -> 3) can expect {}
```