import java.nio.file.*;
import java.time.*;
import java.util.*;



class Data 
{
    static java.time.format.DateTimeFormatter DATE = java.time.format.DateTimeFormatter.ofPattern("MM-dd-yyyy");
    static java.time.format.DateTimeFormatter TIME = java.time.format.DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss");

    List<String> managers               = new ArrayList<>();
    List<String> operators              = new ArrayList<>();
    Map<String, Service> services       = new HashMap<>(); // service code to service in O(1)
    ServiceRecordRepository records     = new ServiceRecordRepository();
    MemberRepository members            = new MemberRepository();
    ProviderRepository providers        = new ProviderRepository();




    Data() 
    {
        // managers.csv has  number
        for (String line : read("managers.csv")) 
        {
            managers.add(line);
        }

        // operators.csv has  number
        for (String line : read("operators.csv")) 
        {
            operators.add(line);
        }

        // services.csv  is  code,name,feeCents
        for (String line : read("services.csv")) 
        {
            String[] parts = line.split(",");
            services.put(parts[0], new Service(parts[0], parts[1], Integer.parseInt(parts[2])));
        }

        // members.csv is  number,name,active,street,city,state,zip
        for (String line : read("members.csv")) 
        {
            String[] parts = line.split(",");
            Address address = new Address(parts[3], parts[4], parts[5], parts[6]);
            members.members.add(new Member(parts[0], parts[1], parts[2].equals("true"), address));
        }


        // providers.csv is   number,name,street,city,state,zip
        for (String line : read("providers.csv")) 
        {
            String[] parts = line.split(",");
            Address address = new Address(parts[2], parts[3], parts[4], parts[5]);
            providers.providers.add(new Provider(parts[0], parts[1], address));
        }


        // records.csv is received,service_date,provider,member,service_code,comments
        for (String line : read("records.csv")) 
        {
            String[] parts = line.split(",", 6);  //limit of 6 (allows commas in comments )
            LocalDateTime received = LocalDateTime.parse(parts[0], TIME);
            LocalDate serviceDate = LocalDate.parse(parts[1], DATE);
            Provider provider = providers.findProvider(parts[2]);
            Member member = members.findMember(parts[3]);
            Service service = services.get(parts[4]);
            // skip records whose member/provider/service was deleted, reports can't show them
            if (member == null || provider == null || service == null) continue;
            records.records.add(new ServiceRecord(serviceDate, received, member, provider, service, parts[5]));
        }


    }





    // returns linnes except  col names
    static List<String> read(String fileName) {
        try {
            List<String> lines = new ArrayList<>(Files.readAllLines(Path.of("data", fileName)));
            lines.remove(0);
            return lines;
        } catch (Exception e) { // required catching for files
            throw new RuntimeException(e);
        }
    }



    static void write(Path path, String text) {
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, text);
        } catch (Exception e) { //samem
            throw new RuntimeException(e);
        }
    }


}



///////////////////////////////
/// 
record Address(String street, String city, String state, String zip) {}
record Member(String number, String name, boolean active, Address address) {}
record Provider(String number, String name, Address address) {}
record Service(String code, String name, int feeCents) {}
record ServiceRecord(LocalDate serviceDate, LocalDateTime receivedDateTime, Member member, Provider provider, Service service, String comments) {}





/////// CSV FILES
class MemberRepository {
List<Member> members = new ArrayList<>();

Member findMember(String memberId) {
    for (Member m : members) 
    {
        if ( m.number().equals(memberId) ) return m;
    }
    return null;
}

void save(Member member){
    members.remove(findMember(member.number( )));
    members.add(member);
    writeFile();
}

void delete(String memberId) {
    members.remove(findMember(memberId));
    writeFile();
}

void writeFile() 
{
    String text= "number,name,active,street,city,state,zip\n";
    for (Member m : members) 
    {
        Address a= m.address();
        text+= String.join(",", m.number(), m.name(), "" + m.active(), a.street(), a.city(), a.state(), a.zip())+"\n";
    }

    Data.write(Path.of("data", "members.csv"), text);
}

}




class ProviderRepository 
{
List<Provider> providers = new ArrayList<>();

Provider findProvider(String providerId) {
    for (Provider p : providers) 
    {
        if (p.number().equals(providerId)) return p;
    }
    return null;
}


void save(Provider provider){
    providers.remove(findProvider(provider.number()));
    providers.add(provider);
    writeFile();
}

void delete(String providerId) {
    providers.remove(findProvider(providerId));
    writeFile();
}

void writeFile() 
{
    String text = "number,name,street,city,state,zip\n";
    for (Provider p : providers) 
    {
        Address a = p.address();
        text+= String.join(",", p.number(), p.name(), a.street(), a.city(), a.state(), a.zip())+"\n";
    }
    Data.write(Path.of("data", "providers.csv"), text);
}

}





class ServiceRecordRepository 
{
List<ServiceRecord> records = new ArrayList<>();




void save(ServiceRecord record){
    records.add(record);
    String text = "received,service_date,provider,member,service_code,comments\n";
    for (ServiceRecord r : records) 
    {
        String received = Data.TIME.format(r.receivedDateTime());
        String serviceDate = Data.DATE.format(r.serviceDate());
        text += String.join(",", received, serviceDate, r.provider().number(), r.member().number(), r.service().code(), r.comments())+"\n"; //good designTM
    }
    Data.write(Path.of("data", "records.csv"), text);
}

// records hold the member/provider objects, so swap in the edited one (csv only stores numbers, no rewrite needed)
void replaceMember(Member member) {
    records.replaceAll(r -> !r.member().number().equals(member.number()) ? r
        : new ServiceRecord(r.serviceDate(), r.receivedDateTime(), member, r.provider(), r.service(), r.comments()));
}

void replaceProvider(Provider provider) {
    records.replaceAll(r -> !r.provider().number().equals(provider.number()) ? r
        : new ServiceRecord(r.serviceDate(), r.receivedDateTime(), r.member(), provider, r.service(), r.comments()));
}

//last day - 6 days = billing week 
List<ServiceRecord> findByWeek(LocalDate week) 
{
    LocalDate saturday = week.minusDays(6);
    List<ServiceRecord> result = new ArrayList<>();

    for (ServiceRecord r : records)
    {
        LocalDate received = r.receivedDateTime().toLocalDate();
        if (!received.isBefore(saturday) && !received.isAfter(week)) 
        { result.add(r); }
    }
    return result;
}


}
