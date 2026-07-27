package org.canivora.predicate;
import org.canivora.entity.CityEntity;
import org.canivora.entity.CountryEntity;
import org.springframework.stereotype.Component;
import java.util.function.Predicate;
@Component
public class MasterPredicate {
	private MasterPredicate() {
	}

	public static Predicate<CountryEntity> isCountryActive() {
		return country -> country.getStatus().booleanValue() == Boolean.TRUE;
	}

	public static Predicate<CityEntity> isCityActive() {
		return city -> city.getStatus().booleanValue() == Boolean.TRUE;
	}

/*	public static Predicate<PackageEntity> isPackageActiveAndNotExpired() {
		return packageEntity -> BooleanUtils.isTrue(packageEntity.getStatus()) && BooleanUtils.isTrue(packageEntity.getIsActive()) &&
				(ObjectUtils.isNotEmpty(packageEntity.getPackageEndDate()) ?
						(packageEntity.getPackageStartDate().isEqual(LocalDate.now())
                                || packageEntity.getPackageStartDate().isBefore(LocalDate.now())) &&
                                (packageEntity.getPackageEndDate().isEqual(LocalDate.now())
                                        || packageEntity.getPackageEndDate().isAfter(LocalDate.now())) : Boolean.TRUE);
	}

	public static Predicate<PackageEntity> isPackageExisting() {
		return packageDTO -> ObjectUtils.isNotEmpty(packageDTO.getStatus()) && BooleanUtils.isTrue(packageDTO.getStatus());
	}*/
}