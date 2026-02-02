package cloudsimlab;

import org.cloudbus.cloudsim.allocationpolicies.VmAllocationPolicySimple;
import org.cloudbus.cloudsim.allocationpolicies.VmAllocationPolicyBestFit;
import org.cloudbus.cloudsim.brokers.DatacenterBrokerSimple;
import org.cloudbus.cloudsim.cloudlets.Cloudlet;
import org.cloudbus.cloudsim.cloudlets.CloudletSimple;
import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.datacenters.Datacenter;
import org.cloudbus.cloudsim.datacenters.DatacenterSimple;
import org.cloudbus.cloudsim.hosts.Host;
import org.cloudbus.cloudsim.hosts.HostSimple;
import org.cloudbus.cloudsim.resources.Pe;
import org.cloudbus.cloudsim.resources.PeSimple;
import org.cloudbus.cloudsim.schedulers.vm.VmSchedulerTimeShared;
import org.cloudbus.cloudsim.schedulers.cloudlet.CloudletSchedulerTimeShared;
import org.cloudbus.cloudsim.vms.Vm;
import org.cloudbus.cloudsim.vms.VmSimple;

import java.util.ArrayList;
import java.util.List;

public class App {

    private static final int HOST_PES = 2;
    private static final int HOST_RAM = 2048; // MB
    private static final long HOST_STORAGE = 8000; // MB
    private static final long HOST_BW = 10000;

    public static void main(String[] args) {

        System.out.println("=== POLICY: VmAllocationPolicySimple ===");
        runSimulation(new VmAllocationPolicySimple());

        System.out.println("\n\n=== POLICY: VmAllocationPolicySimpleLinear ===");
        runSimulation(new VmAllocationPolicyBestFit());
    }

    private static void runSimulation(org.cloudbus.cloudsim.allocationpolicies.VmAllocationPolicy policy) {

        CloudSim simulation = new CloudSim();

        Datacenter datacenter = createDatacenter(simulation, policy);
        DatacenterBrokerSimple broker = new DatacenterBrokerSimple(simulation);

        List<Vm> vmList = createVms();
        List<Cloudlet> cloudletList = createCloudlets();

        broker.submitVmList(vmList);
        broker.submitCloudletList(cloudletList);

        simulation.start();

        printResults(broker.getCloudletFinishedList(), vmList);
    }

    private static Datacenter createDatacenter(CloudSim simulation,
                                              org.cloudbus.cloudsim.allocationpolicies.VmAllocationPolicy policy) {

        List<Pe> peList = new ArrayList<>();
        for (int i = 0; i < HOST_PES; i++) {
            peList.add(new PeSimple(1000));
        }

        Host host = new HostSimple(HOST_RAM, HOST_BW, HOST_STORAGE, peList);
        host.setVmScheduler(new VmSchedulerTimeShared());

        List<Host> hostList = new ArrayList<>();
        hostList.add(host);

        return new DatacenterSimple(simulation, hostList, policy);
    }

    private static List<Vm> createVms() {
        List<Vm> list = new ArrayList<>();

        for (int i = 0; i < 4; i++) {
            Vm vm = new VmSimple(1000, 1);
            vm.setRam(1024).setBw(1000).setSize(1000);
            vm.setCloudletScheduler(new CloudletSchedulerTimeShared());
            list.add(vm);
        }
        return list;
    }

    private static List<Cloudlet> createCloudlets() {
        List<Cloudlet> list = new ArrayList<>();

        for (int i = 0; i < 4; i++) {
            Cloudlet cloudlet = new CloudletSimple(2000, 1);
            cloudlet.setSizes(300);
            list.add(cloudlet);
        }
        return list;
    }

    private static void printResults(List<Cloudlet> finishedCloudlets, List<Vm> vms) {

        System.out.println("\nCloudlet Results:");
        for (Cloudlet c : finishedCloudlets) {
            System.out.printf("Cloudlet %d | VM %d | Start: %.2f | Finish: %.2f | CPU Time: %.2f\n",
                    c.getId(),
                    c.getVm().getId(),
                    c.getExecStartTime(),
                    c.getFinishTime(),
                    c.getActualCpuTime());
        }

        System.out.println("\nVM Resource Usage:");
        for (Vm vm : vms) {
            System.out.printf("VM %d | CPU Utilization: %.2f%% | RAM Used: %d MB\n",
                    vm.getId(),
                    vm.getCpuPercentUtilization() * 100,
                    vm.getRam().getAllocatedResource());
        }

    }
}

